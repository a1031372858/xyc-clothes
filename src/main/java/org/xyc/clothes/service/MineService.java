package org.xyc.clothes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.xyc.clothes.common.auth.CurrentUser;
import org.xyc.clothes.common.constant.ItemCategoryConstant;
import org.xyc.clothes.mapper.ItemMapper;
import org.xyc.clothes.mapper.WearLogMapper;
import org.xyc.clothes.model.po.ItemPO;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.vo.FavoriteItemVO;
import org.xyc.clothes.model.vo.MineVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author xuyachang
 * @date 2026-12-25
 */
@Service
@RequiredArgsConstructor
public class MineService {

    private static final String[] CATEGORIES = {
            ItemCategoryConstant.COAT,
            ItemCategoryConstant.INNER,
            ItemCategoryConstant.PANTS,
            ItemCategoryConstant.SHOES
    };

    private final ItemMapper itemMapper;

    private final WearLogMapper wearLogMapper;

    public MineVO summary(String category) {
        String categoryCode = null;
        boolean unknownCategory = false;
        if (category != null && !category.trim().isEmpty()) {
            categoryCode = category.trim();
            if (!isCategory(categoryCode)) {
                unknownCategory = true;
            }
        }

        List<ItemPO> items = itemMapper.selectList(new LambdaQueryWrapper<ItemPO>()
                .eq(ItemPO::getUserId, CurrentUser.id()));
        List<WearLogPO> logs = wearLogMapper.selectList(new LambdaQueryWrapper<WearLogPO>()
                .eq(WearLogPO::getUserId, CurrentUser.id())
                .select(WearLogPO::getItemId, WearLogPO::getWornAt));

        Map<Long, Long> wearCounts = new HashMap<Long, Long>();
        Map<Long, LocalDateTime> lastWorn = new HashMap<Long, LocalDateTime>();
        Set<LocalDate> wornDates = new HashSet<LocalDate>();
        LocalDate firstWorn = null;
        for (WearLogPO log : logs) {
            if (log.getWornAt() != null) {
                LocalDate wornDate = log.getWornAt().toLocalDate();
                wornDates.add(wornDate);
                if (firstWorn == null || wornDate.isBefore(firstWorn)) {
                    firstWorn = wornDate;
                }
            }
            if (log.getItemId() == null) {
                continue;
            }
            Long count = wearCounts.get(log.getItemId());
            wearCounts.put(log.getItemId(), count == null ? 1L : count + 1L);
            if (log.getWornAt() != null) {
                LocalDateTime previous = lastWorn.get(log.getItemId());
                if (previous == null || log.getWornAt().isAfter(previous)) {
                    lastWorn.put(log.getItemId(), log.getWornAt());
                }
            }
        }

        int itemCount = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        if (!unknownCategory) {
            for (ItemPO item : items) {
                if (categoryCode != null && !categoryCode.equals(item.getCategory())) {
                    continue;
                }
                itemCount++;
                if (item.getPrice() != null) {
                    totalValue = totalValue.add(item.getPrice());
                }
            }
        }

        MineVO vo = new MineVO();
        vo.setItemCount(itemCount);
        vo.setTotalValue(totalValue.setScale(2, RoundingMode.HALF_UP));
        vo.setWearDays(wornDates.size());
        vo.setFirstWornDate(firstWorn == null ? null : firstWorn.toString());
        vo.setFavorites(pickFavorites(items, wearCounts, lastWorn));
        return vo;
    }

    private List<FavoriteItemVO> pickFavorites(List<ItemPO> items, Map<Long, Long> wearCounts,
                                               Map<Long, LocalDateTime> lastWorn) {
        List<FavoriteItemVO> favorites = new ArrayList<FavoriteItemVO>();
        for (String category : CATEGORIES) {
            ItemPO best = null;
            for (ItemPO item : items) {
                if (!category.equals(item.getCategory())) {
                    continue;
                }
                long count = wearCount(wearCounts, item.getId());
                if (count <= 0) {
                    continue;
                }
                if (best == null || better(item, best, wearCounts, lastWorn)) {
                    best = item;
                }
            }
            if (best == null) {
                continue;
            }
            FavoriteItemVO favorite = new FavoriteItemVO();
            favorite.setCategory(best.getCategory());
            favorite.setName(best.getName());
            favorite.setItemCode(best.getItemCode());
            favorite.setPrice(best.getPrice());
            favorite.setWearCount(wearCount(wearCounts, best.getId()));
            favorites.add(favorite);
        }
        return favorites;
    }

    private boolean better(ItemPO candidate, ItemPO current, Map<Long, Long> wearCounts,
                           Map<Long, LocalDateTime> lastWorn) {
        long candidateCount = wearCount(wearCounts, candidate.getId());
        long currentCount = wearCount(wearCounts, current.getId());
        if (candidateCount != currentCount) {
            return candidateCount > currentCount;
        }
        LocalDateTime candidateWorn = lastWorn.get(candidate.getId());
        LocalDateTime currentWorn = lastWorn.get(current.getId());
        if (candidateWorn != null && currentWorn != null && !candidateWorn.equals(currentWorn)) {
            return candidateWorn.isAfter(currentWorn);
        }
        if (candidateWorn != null && currentWorn == null) {
            return true;
        }
        if (candidateWorn == null && currentWorn != null) {
            return false;
        }
        return candidate.getId() < current.getId();
    }

    private long wearCount(Map<Long, Long> wearCounts, Long itemId) {
        Long count = wearCounts.get(itemId);
        return count == null ? 0L : count;
    }

    private boolean isCategory(String category) {
        return ItemCategoryConstant.COAT.equals(category)
                || ItemCategoryConstant.INNER.equals(category)
                || ItemCategoryConstant.PANTS.equals(category)
                || ItemCategoryConstant.SHOES.equals(category);
    }
}
