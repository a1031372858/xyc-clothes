package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xyc.clothes.common.auth.CurrentUser;
import org.xyc.clothes.common.constant.ItemCategoryConstant;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.mapper.ItemMapper;
import org.xyc.clothes.mapper.WearLogMapper;
import org.xyc.clothes.model.po.ItemPO;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.request.OutfitPieceRequest;
import org.xyc.clothes.model.request.OutfitRequest;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.vo.OutfitYesterdayPieceVO;
import org.xyc.clothes.model.vo.OutfitYesterdayVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author xuyachang
 * @date 2026-12-17
 */
@Service
@RequiredArgsConstructor
public class OutfitService {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final DateTimeFormatter DATE_TIME_MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final ItemMapper itemMapper;

    private final WearLogMapper wearLogMapper;

    public OutfitYesterdayVO yesterday() {
        LocalDate yesterday = LocalDate.now(ZONE).minusDays(1);
        List<WearLogPO> logs = wearLogMapper.selectList(new LambdaQueryWrapper<WearLogPO>()
                .eq(WearLogPO::getUserId, CurrentUser.id())
                .ge(WearLogPO::getWornAt, yesterday.atStartOfDay())
                .lt(WearLogPO::getWornAt, yesterday.plusDays(1).atStartOfDay())
                .orderByAsc(WearLogPO::getId));
        Map<Long, ItemPO> activeItems = new HashMap<Long, ItemPO>();
        List<ItemPO> owned = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>().eq(ItemPO::getUserId, CurrentUser.id()));
        for (ItemPO item : owned) {
            activeItems.put(item.getId(), item);
        }
        Map<Long, String> categories = new HashMap<Long, String>();
        List<ItemPO> allItems = itemMapper.selectIdPriceCategoryIncludingDeleted(CurrentUser.id());
        for (ItemPO item : allItems) {
            categories.put(item.getId(), item.getCategory());
        }
        List<OutfitYesterdayPieceVO> items = new ArrayList<OutfitYesterdayPieceVO>();
        for (WearLogPO log : logs) {
            OutfitYesterdayPieceVO piece = new OutfitYesterdayPieceVO();
            piece.setItemId(log.getItemId());
            piece.setItemName(log.getItemName());
            piece.setCategory(categories.get(log.getItemId()));
            piece.setDeleted(log.getItemId() == null || !activeItems.containsKey(log.getItemId()));
            items.add(piece);
        }
        Collections.sort(items, new Comparator<OutfitYesterdayPieceVO>() {
            @Override
            public int compare(OutfitYesterdayPieceVO left, OutfitYesterdayPieceVO right) {
                return Integer.compare(categoryOrder(left.getCategory()), categoryOrder(right.getCategory()));
            }
        });
        OutfitYesterdayVO result = new OutfitYesterdayVO();
        result.setWornDate(yesterday.format(DATE));
        result.setItems(items);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportResult save(OutfitRequest request) {
        ImportResult result = new ImportResult();
        if (request == null) {
            result.getErrors().add("请提交穿搭内容");
            return result;
        }
        LocalDateTime wornAt = parseWornAt(request.getWornAt(), result);
        List<OutfitPieceRequest> items = request.getItems() == null
                ? Collections.<OutfitPieceRequest>emptyList() : request.getItems();
        if (items.isEmpty()) {
            result.getErrors().add("请至少选择一件衣服");
        }
        List<ItemPO> owned = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>().eq(ItemPO::getUserId, CurrentUser.id()));
        Map<Long, ItemPO> byId = new HashMap<Long, ItemPO>();
        Map<String, List<ItemPO>> byName = new HashMap<String, List<ItemPO>>();
        for (ItemPO item : owned) {
            byId.put(item.getId(), item);
            addByName(byName, item.getName(), item);
        }
        Set<String> namesToCreate = new HashSet<String>();
        for (int i = 0; i < items.size(); i++) {
            validatePiece(items.get(i), i + 1, byId, byName, namesToCreate, result);
        }
        if (!result.getErrors().isEmpty()) {
            return result;
        }
        Map<String, ItemPO> createdByName = new HashMap<String, ItemPO>();
        int count = 0;
        for (OutfitPieceRequest piece : items) {
            ItemPO item = resolveItem(piece, byId, byName, createdByName);
            WearLogPO log = new WearLogPO();
            log.setUserId(CurrentUser.id());
            log.setItemId(item.getId());
            log.setItemName(item.getName());
            log.setItemCode(item.getItemCode());
            log.setWornAt(wornAt);
            wearLogMapper.insert(log);
            count++;
        }
        result.setSuccessCount(count);
        return result;
    }

    private void validatePiece(OutfitPieceRequest piece, int pieceNumber, Map<Long, ItemPO> byId,
                               Map<String, List<ItemPO>> byName, Set<String> namesToCreate, ImportResult result) {
        String prefix = "第" + pieceNumber + "件：";
        if (piece == null) {
            result.getErrors().add(prefix + "请选择已有衣服或填写新衣服");
            return;
        }
        if (piece.getItemId() != null) {
            if (!byId.containsKey(piece.getItemId())) {
                result.getErrors().add(prefix + "衣服不存在或已删除");
            }
            return;
        }
        piece.setName(ExcelHelper.trimToNull(piece.getName()));
        piece.setCategory(ExcelHelper.trimToNull(piece.getCategory()));
        piece.setItemCode(ExcelHelper.trimToNull(piece.getItemCode()));
        piece.setPurchasedAt(ExcelHelper.trimToNull(piece.getPurchasedAt()));
        if (piece.getName() == null) {
            result.getErrors().add(prefix + "请选择已有衣服或填写新衣服名称");
            return;
        }
        if (piece.getName().length() > 128) {
            result.getErrors().add(prefix + "名称不能超过128个字符");
        }
        if (piece.getItemCode() != null && piece.getItemCode().length() > 16) {
            result.getErrors().add(prefix + "衣服编码不能超过16个字符");
        }
        String priceError = checkPrice(piece.getPrice());
        if (priceError != null) {
            result.getErrors().add(prefix + priceError);
        }
        if (piece.getPurchasedAt() != null && parseDateTime(piece.getPurchasedAt()) == null) {
            result.getErrors().add(prefix + "购买时间格式应为 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss");
        }
        List<ItemPO> matched = byName.get(piece.getName());
        if (matched != null && matched.size() > 1) {
            result.getErrors().add(prefix + "存在多件同名衣服");
            return;
        }
        if (matched != null || namesToCreate.contains(piece.getName())) {
            return;
        }
        if (piece.getCategory() == null) {
            result.getErrors().add(prefix + "分类不能为空");
        } else if (!isCategory(piece.getCategory())) {
            result.getErrors().add(prefix + "分类只能是 COAT、INNER、PANTS、SHOES");
        }
        if (!hasErrorForRow(result, prefix)) {
            namesToCreate.add(piece.getName());
        }
    }

    private ItemPO resolveItem(OutfitPieceRequest piece, Map<Long, ItemPO> byId, Map<String, List<ItemPO>> byName,
                               Map<String, ItemPO> createdByName) {
        if (piece.getItemId() != null) {
            return byId.get(piece.getItemId());
        }
        List<ItemPO> matched = byName.get(piece.getName());
        if (matched != null && matched.size() == 1) {
            return matched.get(0);
        }
        ItemPO created = createdByName.get(piece.getName());
        if (created != null) {
            return created;
        }
        ItemPO item = new ItemPO();
        item.setUserId(CurrentUser.id());
        item.setCategory(piece.getCategory());
        item.setName(piece.getName());
        item.setItemCode(piece.getItemCode());
        item.setPrice(piece.getPrice());
        item.setPurchasedAt(parseDateTime(piece.getPurchasedAt()));
        itemMapper.insert(item);
        createdByName.put(piece.getName(), item);
        addByName(byName, piece.getName(), item);
        return item;
    }

    private void addByName(Map<String, List<ItemPO>> byName, String name, ItemPO item) {
        if (name == null) {
            return;
        }
        List<ItemPO> group = byName.get(name);
        if (group == null) {
            group = new ArrayList<ItemPO>();
            byName.put(name, group);
        }
        group.add(item);
    }

    private LocalDateTime parseWornAt(String text, ImportResult result) {
        if (ExcelHelper.blank(text)) {
            result.getErrors().add("穿着时间不能为空");
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE).atStartOfDay();
        } catch (DateTimeParseException ex) {
            result.getErrors().add("穿着时间格式应为 yyyy-MM-dd");
            return null;
        }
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

    private boolean isCategory(String category) {
        return ItemCategoryConstant.COAT.equals(category)
                || ItemCategoryConstant.INNER.equals(category)
                || ItemCategoryConstant.PANTS.equals(category)
                || ItemCategoryConstant.SHOES.equals(category);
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

    private boolean hasErrorForRow(ImportResult result, String prefix) {
        for (String error : result.getErrors()) {
            if (error.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private int categoryOrder(String category) {
        if (ItemCategoryConstant.COAT.equals(category)) {
            return 0;
        }
        if (ItemCategoryConstant.INNER.equals(category)) {
            return 1;
        }
        if (ItemCategoryConstant.PANTS.equals(category)) {
            return 2;
        }
        if (ItemCategoryConstant.SHOES.equals(category)) {
            return 3;
        }
        return 4;
    }
}
