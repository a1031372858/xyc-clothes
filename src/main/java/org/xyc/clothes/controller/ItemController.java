package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.common.exception.BizException;
import org.xyc.clothes.model.request.ItemCreateRequest;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;
import org.xyc.clothes.model.vo.ItemListVO;
import org.xyc.clothes.model.vo.ItemOptionVO;
import org.xyc.clothes.service.ItemService;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@RestController
@RequestMapping("/api/item")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    /**
     * 分页查询当前登录用户的衣服列表，每页 20 条，不含已软删除的数据。可按种类、名称、价格范围、穿衣次数范围筛选，结果带穿衣次数。category 传 COAT、INNER、PANTS、SHOES。sort 传 price 或 wearCount，order 传 asc 或 desc，相同值再按 id 升序。不传 sort 时按穿衣次数降序。page 从 1 开始
     */
    @GetMapping("/list")
    public PageResult<ItemListVO> listItems(@RequestParam(value = "category", required = false) String category,
                                            @RequestParam(value = "name", required = false) String name,
                                            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                                            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                                            @RequestParam(value = "minWearCount", required = false) Integer minWearCount,
                                            @RequestParam(value = "maxWearCount", required = false) Integer maxWearCount,
                                            @RequestParam(value = "sort", required = false) String sort,
                                            @RequestParam(value = "order", required = false) String order,
                                            @RequestParam(value = "page", required = false) Integer page) {
        return itemService.listItems(category, name, minPrice, maxPrice, minWearCount, maxWearCount, sort, order, page);
    }

    /**
     * 查询当前登录用户未删除的衣服选项，供穿搭下拉列表使用，不分页
     */
    @GetMapping("/options")
    public List<ItemOptionVO> listOptions() {
        return itemService.listOptions();
    }

    /**
     * 为当前登录用户新增一件衣服。分类传 COAT、INNER、PANTS、SHOES，名称必填，价格、购买时间和图片可空。购买时间格式为 yyyy-MM-dd，也可带时分秒。图片只支持 jpg、png、webp
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ItemListVO createItem(@RequestParam("category") String category,
                                 @RequestParam("name") String name,
                                 @RequestParam(value = "price", required = false) String price,
                                 @RequestParam(value = "purchasedAt", required = false) String purchasedAt,
                                 @RequestParam(value = "image", required = false) MultipartFile image) {
        ItemCreateRequest request = new ItemCreateRequest();
        request.setCategory(category);
        request.setName(name);
        request.setPrice(parsePrice(price));
        request.setPurchasedAt(purchasedAt);
        return itemService.createItem(request, image);
    }

    /**
     * 读取当前登录用户某件衣服的图片。没有图片或不属于当前用户时返回错误提示
     */
    @GetMapping("/image")
    public void image(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        itemService.writeImage(id, response);
    }

    /**
     * 通过 Excel 导入衣服。按当前登录用户新增，模板列为分类、名称、价格、购买时间
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importItems(@RequestParam("file") MultipartFile file) {
        return itemService.importItems(file);
    }

    /**
     * 按与列表相同的条件和排序导出全部衣服查询结果，第一列为从 1 开始的序号，包含穿衣次数。category 传 COAT、INNER、PANTS、SHOES，导出列里的分类为中文。sort 传 price 或 wearCount，order 传 asc 或 desc。不传 sort 时按穿衣次数降序
     */
    @GetMapping("/export")
    public void exportItems(@RequestParam(value = "category", required = false) String category,
                            @RequestParam(value = "name", required = false) String name,
                            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                            @RequestParam(value = "minWearCount", required = false) Integer minWearCount,
                            @RequestParam(value = "maxWearCount", required = false) Integer maxWearCount,
                            @RequestParam(value = "sort", required = false) String sort,
                            @RequestParam(value = "order", required = false) String order,
                            HttpServletResponse response) throws IOException {
        itemService.exportItems(category, name, minPrice, maxPrice, minWearCount, maxWearCount, sort, order, response);
    }

    /**
     * 下载衣服导入模板
     */
    @GetMapping("/import-template")
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        itemService.downloadImportTemplate(response);
    }

    private BigDecimal parsePrice(String price) {
        if (price == null || price.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(price.trim());
        } catch (NumberFormatException ex) {
            throw new BizException("价格格式不正确");
        }
    }
}
