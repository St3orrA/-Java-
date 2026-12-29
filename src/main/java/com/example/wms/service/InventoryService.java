package com.example.wms.service;

import com.example.wms.dao.InventoryDao;
import com.example.wms.entity.InventoryItem;

import java.util.List;

/**
 * 库存查询业务层。
 * 库存数量由入库、出库操作维护，本层只提供查询，不提供手工修改。
 */
public class InventoryService {

    private final InventoryDao inventoryDao = new InventoryDao();

    public List<InventoryItem> list(String keyword) {
        return inventoryDao.search(keyword);
    }
}
