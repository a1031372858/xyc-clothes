package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.common.auth.CurrentUser;
import org.xyc.clothes.common.constant.ItemCategoryConstant;
import org.xyc.clothes.common.exception.BizException;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.ItemCategory;
import org.xyc.clothes.excel.ItemExportImageHandler;
import org.xyc.clothes.excel.ItemImportTemplateHandler;
import org.xyc.clothes.mapper.ItemMapper;
import org.xyc.clothes.mapper.WearLogMapper;
import org.xyc.clothes.model.excel.ItemExcel;
import org.xyc.clothes.model.excel.ItemExportExcel;
import org.xyc.clothes.model.po.ItemPO;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.request.ItemCreateRequest;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;
import org.xyc.clothes.model.vo.ItemListVO;
import org.xyc.clothes.model.vo.ItemOptionVO;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Service
@RequiredArgsConstructor
public class ItemService {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final DateTimeFormatter DATE_TIME_MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ItemMapper itemMapper;

    private final WearLogMapper wearLogMapper;

    private final ItemImageStore itemImageStore;

    private Long userId() {
        return CurrentUser.id();
    }

    public PageResult<ItemListVO> listItems(String category, String name, BigDecimal minPrice, BigDecimal maxPrice,
                                            Integer minWearCount, Integer maxWearCount, String sort, String order,
                                            Integer page) {
        return PageResult.of(queryItems(category, name, minPrice, maxPrice, minWearCount, maxWearCount, sort, order), page);
    }

    public List<ItemOptionVO> listOptions() {
        List<ItemPO> items = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>()
                .eq(ItemPO::getUserId, userId())
                .orderByAsc(ItemPO::getId));
        List<ItemOptionVO> result = new ArrayList<ItemOptionVO>();
        for (ItemPO item : items) {
            ItemOptionVO option = new ItemOptionVO();
            option.setId(item.getId());
            option.setCategory(item.getCategory());
            option.setName(item.getName());
            option.setItemCode(item.getItemCode());
            result.add(option);
        }
        return result;
    }

    private List<ItemListVO> queryItems(String category, String name, BigDecimal minPrice, BigDecimal maxPrice,
                                        Integer minWearCount, Integer maxWearCount, String sort, String order) {
        String sortField = "wearCount";
        boolean ascending = false;
        if (!ExcelHelper.blank(sort)) {
            sortField = sort.trim();
            String sortOrder = order == null ? "" : order.trim();
            if ((!"price".equals(sortField) && !"wearCount".equals(sortField))
                    || (!"asc".equals(sortOrder) && !"desc".equals(sortOrder))) {
                return Collections.emptyList();
            }
            ascending = "asc".equals(sortOrder);
        }
        String categoryCode = null;
        if (!ExcelHelper.blank(category)) {
            categoryCode = category.trim();
            if (!isCategory(categoryCode)) {
                return Collections.emptyList();
            }
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            return Collections.emptyList();
        }
        if (minWearCount != null && maxWearCount != null && minWearCount > maxWearCount) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<ItemPO> wrapper = new LambdaQueryWrapper<ItemPO>()
                .eq(ItemPO::getUserId, userId());
        if (categoryCode != null) {
            wrapper.eq(ItemPO::getCategory, categoryCode);
        }
        if (!ExcelHelper.blank(name)) {
            wrapper.like(ItemPO::getName, escapeLike(name.trim()));
        }
        if (minPrice != null || maxPrice != null) {
            wrapper.isNotNull(ItemPO::getPrice);
            if (minPrice != null) {
                wrapper.ge(ItemPO::getPrice, minPrice);
            }
            if (maxPrice != null) {
                wrapper.le(ItemPO::getPrice, maxPrice);
            }
        }
        wrapper.orderByAsc(ItemPO::getId);
        List<ItemPO> items = itemMapper.selectList(wrapper);
        Map<Long, Long> wearCounts = loadWearCounts();
        List<ItemListVO> result = new ArrayList<ItemListVO>();
        for (ItemPO item : items) {
            long wearCount = wearCounts.containsKey(item.getId()) ? wearCounts.get(item.getId()) : 0L;
            if (minWearCount != null && wearCount < minWearCount) {
                continue;
            }
            if (maxWearCount != null && wearCount > maxWearCount) {
                continue;
            }
            result.add(toListVO(item, wearCount));
        }
        if (sortField != null) {
            sortItems(result, sortField, ascending);
        }
        return result;
    }

    private void sortItems(List<ItemListVO> items, final String sortField, final boolean ascending) {
        Collections.sort(items, new Comparator<ItemListVO>() {
            @Override
            public int compare(ItemListVO left, ItemListVO right) {
                int compared = compareSortValue(left, right, sortField, ascending);
                if (compared != 0) {
                    return compared;
                }
                return compareId(left.getId(), right.getId());
            }
        });
    }

    private int compareSortValue(ItemListVO left, ItemListVO right, String sortField, boolean ascending) {
        if ("price".equals(sortField)) {
            int nullOrder = compareNull(left.getPrice(), right.getPrice());
            if (nullOrder != 0 || left.getPrice() == null) {
                return nullOrder;
            }
            int compared = left.getPrice().compareTo(right.getPrice());
            return ascending ? compared : -compared;
        }
        int nullOrder = compareNull(left.getWearCount(), right.getWearCount());
        if (nullOrder != 0) {
            return nullOrder;
        }
        int compared = left.getWearCount().compareTo(right.getWearCount());
        return ascending ? compared : -compared;
    }

    private int compareNull(Object left, Object right) {
        if (left == null && right == null) {
            return 0;
        }
        if (left == null) {
            return 1;
        }
        if (right == null) {
            return -1;
        }
        return 0;
    }

    private int compareId(Long left, Long right) {
        if (left == null && right == null) {
            return 0;
        }
        if (left == null) {
            return 1;
        }
        if (right == null) {
            return -1;
        }
        return left.compareTo(right);
    }

    private Map<Long, Long> loadWearCounts() {
        List<WearLogPO> logs = wearLogMapper.selectList(new LambdaQueryWrapper<WearLogPO>()
                .eq(WearLogPO::getUserId, userId())
                .select(WearLogPO::getItemId));
        Map<Long, Long> wearCounts = new HashMap<Long, Long>();
        for (WearLogPO log : logs) {
            if (log.getItemId() == null) {
                continue;
            }
            Long count = wearCounts.get(log.getItemId());
            wearCounts.put(log.getItemId(), count == null ? 1L : count + 1L);
        }
        return wearCounts;
    }

    private ItemListVO toListVO(ItemPO item, long wearCount) {
        ItemListVO vo = new ItemListVO();
        vo.setId(item.getId());
        vo.setUserId(item.getUserId());
        vo.setCategory(item.getCategory());
        vo.setName(item.getName());
        vo.setItemCode(item.getItemCode());
        vo.setPrice(item.getPrice());
        vo.setPurchasedAt(item.getPurchasedAt());
        vo.setNote(item.getNote());
        vo.setImagePath(item.getImagePath());
        vo.setHasImage(item.getImagePath() != null && !item.getImagePath().trim().isEmpty());
        vo.setCreatedAt(item.getCreatedAt());
        vo.setUpdatedAt(item.getUpdatedAt());
        vo.setWearCount(wearCount);
        return vo;
    }

    private boolean isCategory(String category) {
        return ItemCategoryConstant.COAT.equals(category)
                || ItemCategoryConstant.INNER.equals(category)
                || ItemCategoryConstant.PANTS.equals(category)
                || ItemCategoryConstant.SHOES.equals(category);
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Transactional(rollbackFor = Exception.class)
    public ItemListVO createItem(ItemCreateRequest request, MultipartFile image) {
        if (request == null) {
            throw new BizException("请填写衣服信息");
        }
        String category = ExcelHelper.trimToNull(request.getCategory());
        String name = ExcelHelper.trimToNull(request.getName());
        if (category == null) {
            throw new BizException("分类不能为空");
        }
        if (!isCategory(category)) {
            throw new BizException("分类只能是 COAT、INNER、PANTS、SHOES");
        }
        if (name == null) {
            throw new BizException("名称不能为空");
        }
        if (name.length() > 128) {
            throw new BizException("名称不能超过128个字符");
        }
        String priceError = checkPrice(request.getPrice());
        if (priceError != null) {
            throw new BizException(priceError);
        }
        LocalDateTime purchasedAt = null;
        if (!ExcelHelper.blank(request.getPurchasedAt())) {
            purchasedAt = parseDateTime(request.getPurchasedAt());
            if (purchasedAt == null) {
                throw new BizException("购买时间格式应为 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss");
            }
        }
        ItemPO item = new ItemPO();
        item.setUserId(userId());
        item.setCategory(category);
        item.setName(name);
        item.setPrice(request.getPrice());
        item.setPurchasedAt(purchasedAt);
        itemMapper.insert(item);
        if (image != null && !image.isEmpty()) {
            String imagePath = itemImageStore.save(userId(), item.getId(), image);
            item.setImagePath(imagePath);
            itemMapper.updateById(item);
        }
        return toListVO(item, 0L);
    }

    public void writeImage(Long id, HttpServletResponse response) throws IOException {
        if (id == null) {
            throw new BizException("衣服不存在");
        }
        ItemPO item = itemMapper.selectOne(new LambdaQueryWrapper<ItemPO>()
                .eq(ItemPO::getId, id)
                .eq(ItemPO::getUserId, userId()));
        if (item == null || ExcelHelper.blank(item.getImagePath())) {
            throw new BizException("衣服图片不存在");
        }
        File file = itemImageStore.resolve(item.getImagePath());
        if (file == null) {
            throw new BizException("衣服图片不存在");
        }
        response.setContentType(itemImageStore.contentType(file));
        Files.copy(file.toPath(), response.getOutputStream());
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportResult importItems(MultipartFile file) {
        ImportResult result = new ImportResult();
        String fileError = ExcelHelper.checkFile(file);
        if (fileError != null) {
            result.getErrors().add(fileError);
            return result;
        }
        List<ItemExcel> rawRows;
        try {
            rawRows = ExcelHelper.read(file, ItemExcel.class);
        } catch (Exception ex) {
            result.getErrors().add(ExcelHelper.readError(ex));
            return result;
        }
        List<ItemExcel> rows = new ArrayList<ItemExcel>();
        List<Integer> rowNumbers = new ArrayList<Integer>();
        for (int i = 0; i < rawRows.size(); i++) {
            ItemExcel row = rawRows.get(i);
            if (row == null || row.emptyRow()) {
                continue;
            }
            row.setCategory(ExcelHelper.trimToNull(row.getCategory()));
            row.setName(ExcelHelper.trimToNull(row.getName()));
            rows.add(row);
            rowNumbers.add(i + 2);
        }
        if (rows.isEmpty()) {
            result.getErrors().add("文件中没有可导入的数据行");
            return result;
        }

        for (int i = 0; i < rows.size(); i++) {
            validateRow(rows.get(i), rowNumbers.get(i), result);
        }
        if (!result.getErrors().isEmpty()) {
            return result;
        }
        for (ItemExcel row : rows) {
            save(row);
        }
        result.setSuccessCount(rows.size());
        return result;
    }

    public void exportItems(String category, String name, BigDecimal minPrice, BigDecimal maxPrice,
                            Integer minWearCount, Integer maxWearCount, String sort, String order,
                            HttpServletResponse response) throws IOException {
        List<ItemListVO> items = queryItems(category, name, minPrice, maxPrice, minWearCount, maxWearCount, sort, order);
        List<ItemExportExcel> rows = new ArrayList<ItemExportExcel>();
        for (int i = 0; i < items.size(); i++) {
            ItemListVO item = items.get(i);
            ItemExportExcel row = new ItemExportExcel();
            row.setSeq(i + 1);
            row.setCategory(ItemCategory.toLabel(item.getCategory()));
            row.setName(item.getName());
            row.setPrice(item.getPrice());
            row.setPurchasedAt(item.getPurchasedAt());
            row.setWearCount(item.getWearCount());
            File imageFile = itemImageStore.resolve(item.getImagePath());
            if (imageFile != null) {
                row.setImage(imageFile);
            }
            rows.add(row);
        }
        ExcelHelper.write(response, "衣服", ItemExportExcel.class, rows, null, null, new ItemExportImageHandler());
    }

    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        ExcelHelper.write(response, "衣服导入模板", ItemExcel.class, Collections.emptyList(),
                null, new ItemImportTemplateHandler());
    }

    private void validateRow(ItemExcel row, int rowNumber, ImportResult result) {
        String prefix = "第" + rowNumber + "行：";
        if (row.getCategory() == null) {
            result.getErrors().add(prefix + "分类不能为空");
        } else {
            String categoryCode = ItemCategory.toCode(row.getCategory());
            if (categoryCode == null) {
                result.getErrors().add(prefix + "分类只能是 外套、内搭、裤子、鞋子");
            } else {
                row.setCategory(categoryCode);
            }
        }
        if (row.getName() == null) {
            result.getErrors().add(prefix + "名称不能为空");
        } else if (row.getName().length() > 128) {
            result.getErrors().add(prefix + "名称不能超过128个字符");
        }
        String priceError = checkPrice(row.getPrice());
        if (priceError != null) {
            result.getErrors().add(prefix + priceError);
        }
    }

    private String checkPrice(BigDecimal price) {
        if (price == null) {
            return null;
        }
        if (price.signum() < 0) {
            return "价格不能为负数";
        }
        if (price.stripTrailingZeros().scale() > 2) {
            return "价格最多保留两位小数";
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            return "价格超出范围";
        }
        return null;
    }

    private void save(ItemExcel row) {
        ItemPO item = new ItemPO();
        item.setUserId(userId());
        item.setCategory(row.getCategory());
        item.setName(row.getName());
        item.setPrice(row.getPrice());
        item.setPurchasedAt(row.getPurchasedAt());
        itemMapper.insert(item);
    }

    private LocalDateTime parseDateTime(String text) {
        if (ExcelHelper.blank(text)) {
            return null;
        }
        String value = text.trim().replace('/', '-');
        try {
            if (value.length() == 10) {
                return LocalDate.parse(value, DATE).atStartOfDay();
            }
            if (value.length() == 16) {
                return LocalDateTime.parse(value, DATE_TIME_MINUTE);
            }
            return LocalDateTime.parse(value, DATE_TIME);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
