package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.common.constant.ItemCategoryConstant;
import org.xyc.clothes.excel.CategoryDropDownHandler;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.ItemCategory;
import org.xyc.clothes.mapper.ItemMapper;
import org.xyc.clothes.mapper.UserMapper;
import org.xyc.clothes.mapper.WearLogMapper;
import org.xyc.clothes.model.excel.ItemExcel;
import org.xyc.clothes.model.excel.ItemExportExcel;
import org.xyc.clothes.model.po.ItemPO;
import org.xyc.clothes.model.po.UserPO;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;
import org.xyc.clothes.model.vo.ItemListVO;
import org.xyc.clothes.model.vo.ItemOptionVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Service
@RequiredArgsConstructor
public class ItemService {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private static final Long USER_ID = 1L;

    private final ItemMapper itemMapper;

    private final UserMapper userMapper;

    private final WearLogMapper wearLogMapper;

    public PageResult<ItemListVO> listItems(String category, String name, BigDecimal minPrice, BigDecimal maxPrice,
                                            Integer minWearCount, Integer maxWearCount, String sort, String order,
                                            Integer page) {
        return PageResult.of(queryItems(category, name, minPrice, maxPrice, minWearCount, maxWearCount, sort, order), page);
    }

    public List<ItemOptionVO> listOptions() {
        List<ItemPO> items = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>()
                .eq(ItemPO::getUserId, USER_ID)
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
        String sortField = null;
        boolean ascending = true;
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
                .eq(ItemPO::getUserId, USER_ID);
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
            if (nullOrder != 0) {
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
                .eq(WearLogPO::getUserId, USER_ID)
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
            row.setPhone(ExcelHelper.trimToNull(row.getPhone()));
            row.setCategory(ExcelHelper.trimToNull(row.getCategory()));
            row.setName(ExcelHelper.trimToNull(row.getName()));
            row.setItemCode(ExcelHelper.trimToNull(row.getItemCode()));
            row.setNote(ExcelHelper.trimToNull(row.getNote()));
            rows.add(row);
            rowNumbers.add(i + 2);
        }
        if (rows.isEmpty()) {
            result.getErrors().add("文件中没有可导入的数据行");
            return result;
        }

        Map<String, UserPO> users = loadUsersByPhone(phonesOf(rows));
        Map<Long, ItemPO> existingItems = loadItems(idsOf(rows));
        Set<Long> seenIds = new HashSet<Long>();
        for (int i = 0; i < rows.size(); i++) {
            validateRow(rows.get(i), rowNumbers.get(i), users, existingItems, seenIds, result);
        }
        if (!result.getErrors().isEmpty()) {
            return result;
        }
        for (ItemExcel row : rows) {
            save(row, users.get(row.getPhone()));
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
            row.setItemCode(item.getItemCode());
            row.setPrice(item.getPrice());
            row.setPurchasedAt(item.getPurchasedAt());
            row.setWearCount(item.getWearCount());
            rows.add(row);
        }
        ExcelHelper.write(response, "衣服", ItemExportExcel.class, rows);
    }

    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        ExcelHelper.write(response, "衣服导入模板", ItemExcel.class, Collections.emptyList(),
                Arrays.asList("createdAt", "updatedAt"), new CategoryDropDownHandler(2));
    }

    private void validateRow(ItemExcel row, int rowNumber, Map<String, UserPO> users, Map<Long, ItemPO> existingItems,
                             Set<Long> seenIds, ImportResult result) {
        String prefix = "第" + rowNumber + "行：";
        UserPO user = null;
        if (row.getPhone() == null) {
            result.getErrors().add(prefix + "手机号不能为空");
        } else if (row.getPhone().length() > 20) {
            result.getErrors().add(prefix + "手机号不能超过20个字符");
        } else {
            user = users.get(row.getPhone());
            if (user == null) {
                result.getErrors().add(prefix + "手机号不存在");
            }
        }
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
        if (row.getItemCode() != null && row.getItemCode().length() > 16) {
            result.getErrors().add(prefix + "衣服编码不能超过16个字符");
        }
        if (row.getNote() != null && row.getNote().length() > 512) {
            result.getErrors().add(prefix + "备注不能超过512个字符");
        }
        String priceError = checkPrice(row.getPrice());
        if (priceError != null) {
            result.getErrors().add(prefix + priceError);
        }
        if (row.getId() == null) {
            return;
        }
        if (!seenIds.add(row.getId())) {
            result.getErrors().add(prefix + "衣物ID在文件中重复");
            return;
        }
        ItemPO existing = existingItems.get(row.getId());
        if (existing == null) {
            result.getErrors().add(prefix + "衣物不存在或已删除");
            return;
        }
        if (user != null && !Objects.equals(existing.getUserId(), user.getId())) {
            result.getErrors().add(prefix + "该衣物不属于此手机号");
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

    private void save(ItemExcel row, UserPO user) {
        if (row.getId() == null) {
            ItemPO item = new ItemPO();
            item.setUserId(user.getId());
            item.setCategory(row.getCategory());
            item.setName(row.getName());
            item.setItemCode(row.getItemCode());
            item.setPrice(row.getPrice());
            item.setPurchasedAt(row.getPurchasedAt());
            item.setNote(row.getNote());
            itemMapper.insert(item);
            return;
        }
        LambdaUpdateWrapper<ItemPO> wrapper = new LambdaUpdateWrapper<ItemPO>();
        wrapper.eq(ItemPO::getId, row.getId())
                .set(ItemPO::getCategory, row.getCategory())
                .set(ItemPO::getName, row.getName());
        assignOptional(wrapper, "item_code", ItemPO::getItemCode, row.getItemCode());
        assignOptional(wrapper, "price", ItemPO::getPrice, row.getPrice());
        assignOptional(wrapper, "purchased_at", ItemPO::getPurchasedAt, row.getPurchasedAt());
        assignOptional(wrapper, "note", ItemPO::getNote, row.getNote());
        itemMapper.update(null, wrapper);
    }

    private void assignOptional(LambdaUpdateWrapper<ItemPO> wrapper, String column, SFunction<ItemPO, ?> field, Object value) {
        if (value == null) {
            wrapper.setSql(column + " = null");
        } else {
            wrapper.set(field, value);
        }
    }

    private Set<String> phonesOf(List<ItemExcel> rows) {
        Set<String> phones = new HashSet<String>();
        for (ItemExcel row : rows) {
            if (row.getPhone() != null) {
                phones.add(row.getPhone());
            }
        }
        return phones;
    }

    private Set<Long> idsOf(List<ItemExcel> rows) {
        Set<Long> ids = new HashSet<Long>();
        for (ItemExcel row : rows) {
            if (row.getId() != null) {
                ids.add(row.getId());
            }
        }
        return ids;
    }

    private Map<String, UserPO> loadUsersByPhone(Set<String> phones) {
        if (phones.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserPO> users = userMapper.selectList(new LambdaQueryWrapper<UserPO>().in(UserPO::getPhone, phones));
        Map<String, UserPO> map = new HashMap<String, UserPO>();
        for (UserPO user : users) {
            map.put(user.getPhone(), user);
        }
        return map;
    }

    private Map<Long, ItemPO> loadItems(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ItemPO> items = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>().in(ItemPO::getId, ids));
        Map<Long, ItemPO> map = new HashMap<Long, ItemPO>();
        for (ItemPO item : items) {
            map.put(item.getId(), item);
        }
        return map;
    }
}
