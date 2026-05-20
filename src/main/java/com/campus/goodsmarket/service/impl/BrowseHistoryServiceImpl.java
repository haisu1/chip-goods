package com.campus.goodsmarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.common.UserContext;
import com.campus.goodsmarket.entity.BrowseHistory;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.mapper.BrowseHistoryMapper;
import com.campus.goodsmarket.service.BrowseHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BrowseHistoryServiceImpl extends ServiceImpl<BrowseHistoryMapper, BrowseHistory> implements BrowseHistoryService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addHistory(Long goodsId) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(currentUser.getId());
            history.setGoodsId(goodsId);
            save(history);
        }
    }
}
