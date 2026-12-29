package com.example.wms.service;

import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.InboundDao;
import com.example.wms.dao.InventoryDao;
import com.example.wms.entity.Goods;
import com.example.wms.entity.InboundRecord;
import com.example.wms.exception.BusinessException;
import com.example.wms.exception.DataAccessException;
import com.example.wms.util.DBUtil;
import com.example.wms.util.Locations;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 入库业务层。
 * 入库记录和库存增加在同一个数据库事务中完成。
 */
public class InboundService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final InboundDao inboundDao = new InboundDao();
    private final InventoryDao inventoryDao = new InventoryDao();
    private final GoodsDao goodsDao = new GoodsDao();

    public List<InboundRecord> list(String keyword) {
        return inboundDao.search(keyword);
    }

    public InboundRecord create(long goodsId, String location, int quantity, String source,
                                String operator, String remark) {
        if (quantity <= 0) {
            throw new BusinessException("入库数量必须大于 0。");
        }
        if (location == null || !Locations.contains(location)) {
            throw new BusinessException("请选择有效的库位。");
        }
        Goods goods = goodsDao.findById(goodsId);
        if (goods == null) {
            throw new BusinessException("货物不存在，请刷新后重新选择。");
        }

        String cleanSource = normalize(source);
        if (cleanSource.length() > 100) {
            throw new BusinessException("来源/快递公司长度不能超过 100 个字符。");
        }
        String cleanRemark = normalize(remark);
        if (cleanRemark.length() > 255) {
            throw new BusinessException("备注长度不能超过 255 个字符。");
        }
        String cleanOperator = normalize(operator);
        if (cleanOperator.isEmpty()) {
            throw new BusinessException("操作人不能为空。");
        }
        if (cleanOperator.length() > 32) {
            throw new BusinessException("操作人长度不能超过 32 个字符。");
        }

        LocalDateTime now = LocalDateTime.now().withNano(0);
        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String prefix = "RK" + now.format(DAY_FORMAT) + "-";
                String maxNo = inboundDao.findMaxNoByPrefix(connection, prefix);
                int next = 1;
                if (maxNo != null) {
                    next = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
                }
                String inboundNo = prefix + String.format("%03d", next);

                InboundRecord record = new InboundRecord();
                record.setInboundNo(inboundNo);
                record.setGoodsId(goods.getId());
                record.setGoodsNo(goods.getGoodsNo());
                record.setGoodsName(goods.getName());
                record.setUnit(goods.getUnit());
                record.setLocation(location);
                record.setQuantity(quantity);
                record.setSource(cleanSource);
                record.setOperator(cleanOperator);
                record.setInboundTime(now);
                record.setRemark(cleanRemark);

                inboundDao.insert(connection, record);
                inventoryDao.addStock(connection, goodsId, location, quantity, now);
                connection.commit();
                return record;
            } catch (RuntimeException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(connection, e);
                throw new DataAccessException("入库失败：" + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("入库失败，无法访问数据库：" + e.getMessage(), e);
        }
    }

    private void rollbackQuietly(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
