package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.excel.CategoryDropDownHandler;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.ItemCategory;
import org.xyc.clothes.mapper.ItemMapper;
import org.xyc.clothes.mapper.UserMapper;
import org.xyc.clothes.mapper.WearLogMapper;
import org.xyc.clothes.model.excel.WearLogExcel;
import org.xyc.clothes.model.excel.WearLogExportExcel;
import org.xyc.clothes.model.po.ItemPO;
import org.xyc.clothes.model.po.UserPO;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Service
@RequiredArgsConstructor
public class WearLogService {

    private static final Long USER_ID = 1L;

    private static final DateTimeFormatter WORN_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final WearLogMapper wearLogMapper;

    private final ItemMapper itemMapper;

    private final UserMapper userMapper;

    public PageResult<WearLogPO> listWearLogs(Integer page) {
        return PageResult.of(queryWearLogs(), page);
    }

    private List<WearLogPO> queryWearLogs() {
        return wearLogMapper.selectList(new LambdaQueryWrapper<WearLogPO>()
                .eq(WearLogPO::getUserId, USER_ID)
                .orderByDesc(WearLogPO::getWornAt)
                .orderByDesc(WearLogPO::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportResult importWearLogs(MultipartFile file) {
        ImportResult result = new ImportResult();
        String fileError = ExcelHelper.checkFile(file);
        if (fileError != null) {
            result.getErrors().add(fileError);
            return result;
        }
        List<WearLogExcel> rawRows;
        try {
            rawRows = ExcelHelper.read(file, WearLogExcel.class);
        } catch (Exception ex) {
            result.getErrors().add(ExcelHelper.readError(ex));
            return result;
        }
        List<WearLogExcel> rows = new ArrayList<WearLogExcel>();
        List<Integer> rowNumbers = new ArrayList<Integer>();
        for (int i = 0; i < rawRows.size(); i++) {
            WearLogExcel row = rawRows.get(i);
            if (row == null || row.emptyRow()) {
                continue;
            }
            row.setCategory(ExcelHelper.trimToNull(row.getCategory()));
            row.setName(ExcelHelper.trimToNull(row.getName()));
            row.setItemCode(ExcelHelper.trimToNull(row.getItemCode()));
            rows.add(row);
            rowNumbers.add(i + 2);
        }
        if (rows.isEmpty()) {
            result.getErrors().add("文件中没有可导入的数据行");
            return result;
        }

        Map<String, List<ItemPO>> existingByName = loadItemsByName();
        Set<String> namesToCreate = new HashSet<String>();
        for (int i = 0; i < rows.size(); i++) {
            validateRow(rows.get(i), rowNumbers.get(i), existingByName, namesToCreate, result);
        }
        if (!result.getErrors().isEmpty()) {
            return result;
        }
        LocalDateTime wornAtNow = LocalDateTime.now();
        Map<String, ItemPO> createdByName = new HashMap<String, ItemPO>();
        for (WearLogExcel row : rows) {
            ItemPO item = resolveItem(row, existingByName, createdByName);
            WearLogPO log = new WearLogPO();
            log.setUserId(USER_ID);
            log.setItemId(item.getId());
            log.setItemName(item.getName());
            log.setItemCode(item.getItemCode());
            log.setWornAt(row.getWornAt() == null ? wornAtNow : row.getWornAt());
            wearLogMapper.insert(log);
        }
        result.setSuccessCount(rows.size());
        return result;
    }

    public void exportWearLogs(HttpServletResponse response) throws IOException {
        List<WearLogPO> logs = queryWearLogs();
        Set<Long> userIds = new HashSet<Long>();
        for (WearLogPO log : logs) {
            if (log.getUserId() != null) {
                userIds.add(log.getUserId());
            }
        }
        Map<Long, UserPO> users = loadUsersById(userIds);
        List<WearLogExportExcel> rows = new ArrayList<WearLogExportExcel>();
        for (int i = 0; i < logs.size(); i++) {
            WearLogPO log = logs.get(i);
            WearLogExportExcel row = new WearLogExportExcel();
            row.setSeq(i + 1);
            UserPO user = users.get(log.getUserId());
            row.setPhone(user == null ? null : user.getPhone());
            row.setItemName(log.getItemName());
            row.setItemCode(log.getItemCode());
            row.setWornAt(log.getWornAt() == null ? null : log.getWornAt().format(WORN_DATE));
            row.setCreatedAt(log.getCreatedAt());
            rows.add(row);
        }
        ExcelHelper.write(response, "穿衣记录", WearLogExportExcel.class, rows);
    }

    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        ExcelHelper.write(response, "穿衣记录导入模板", WearLogExcel.class, Collections.<WearLogExcel>emptyList(),
                null, new CategoryDropDownHandler(0));
    }

    private void validateRow(WearLogExcel row, int rowNumber, Map<String, List<ItemPO>> existingByName,
                             Set<String> namesToCreate, ImportResult result) {
        String prefix = "第" + rowNumber + "行：";
        if (row.getName() == null) {
            result.getErrors().add(prefix + "名称不能为空");
        } else if (row.getName().length() > 128) {
            result.getErrors().add(prefix + "名称不能超过128个字符");
        }
        if (row.getItemCode() != null && row.getItemCode().length() > 16) {
            result.getErrors().add(prefix + "衣服编码不能超过16个字符");
        }
        if (row.getName() == null) {
            return;
        }
        List<ItemPO> matched = existingByName.get(row.getName());
        if (matched != null && matched.size() > 1) {
            result.getErrors().add(prefix + "存在多件同名衣服");
            return;
        }
        if (matched != null && matched.size() == 1) {
            return;
        }
        if (namesToCreate.contains(row.getName())) {
            return;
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
        String priceError = checkPrice(row.getPrice());
        if (priceError != null) {
            result.getErrors().add(prefix + priceError);
        }
        if (result.getErrors().isEmpty() || !hasErrorForRow(result, prefix)) {
            namesToCreate.add(row.getName());
        }
    }

    private boolean hasErrorForRow(ImportResult result, String prefix) {
        for (String error : result.getErrors()) {
            if (error.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private ItemPO resolveItem(WearLogExcel row, Map<String, List<ItemPO>> existingByName, Map<String, ItemPO> createdByName) {
        List<ItemPO> matched = existingByName.get(row.getName());
        if (matched != null && matched.size() == 1) {
            return matched.get(0);
        }
        ItemPO created = createdByName.get(row.getName());
        if (created != null) {
            return created;
        }
        ItemPO item = new ItemPO();
        item.setUserId(USER_ID);
        item.setCategory(row.getCategory());
        item.setName(row.getName());
        item.setItemCode(row.getItemCode());
        item.setPrice(row.getPrice());
        item.setPurchasedAt(row.getPurchasedAt());
        itemMapper.insert(item);
        createdByName.put(row.getName(), item);
        return item;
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

    private Map<String, List<ItemPO>> loadItemsByName() {
        List<ItemPO> items = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>().eq(ItemPO::getUserId, USER_ID));
        Map<String, List<ItemPO>> map = new HashMap<String, List<ItemPO>>();
        for (ItemPO item : items) {
            List<ItemPO> group = map.get(item.getName());
            if (group == null) {
                group = new ArrayList<ItemPO>();
                map.put(item.getName(), group);
            }
            group.add(item);
        }
        return map;
    }

    private Map<Long, UserPO> loadUsersById(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserPO> users = userMapper.selectList(new LambdaQueryWrapper<UserPO>().in(UserPO::getId, userIds));
        Map<Long, UserPO> map = new HashMap<Long, UserPO>();
        for (UserPO user : users) {
            map.put(user.getId(), user);
        }
        return map;
    }
}
