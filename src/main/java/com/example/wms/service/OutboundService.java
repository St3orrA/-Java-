package com.example.wms.service;

import com.example.wms.dao.InventoryDao;
import com.example.wms.dao.OutboundDao;
import com.example.wms.entity.InventoryItem;
import com.example.wms.entity.OutboundRecord;
import com.example.wms.exception.BusinessException;
import com.example.wms.exception.DataAccessException;
import com.example.wms.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 出库业务层。
 * 库存扣减与出库记录在同一个事务中完成，库存不足时拒绝出库。
 */
public class OutboundService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final OutboundDao outboundDao = new OutboundDao();
    private final InventoryDao inventoryDao = new InventoryDao();

    public List<OutboundRecord> list(String keyword) {
        return outboundDao.search(keyword);
    }

    public OutboundRecord create(long inventoryId, int quantity, String target,
                                 String operator, String remark) {
        if (quantity <= 0) {
            throw new BusinessException("出库数量必须大于 0。");
        }
        String cleanTarget = normalize(target);
        if (cleanTarget.isEmpty()) {
            throw new BusinessException("去向/客户不能为空。");
        }
        if (cleanTarget.length() > 100) {
            throw new BusinessException("去向/客户长度不能超过 100 个字符。");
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
                InventoryItem stock = inventoryDao.lockById(connection, inventoryId);
                if (stock == null) {
                    throw new BusinessException("该库存记录已不存在，请刷新后重试。");
                }
                if (quantity > stock.getQuantity()) {
                    throw new BusinessException("库存不足：当前可用 " + stock.getQuantity() + " "
                            + stock.getUnit() + "，本次出库 " + quantity + " " + stock.getUnit() + "。");
                }

                String prefix = "CK" + now.format(DAY_FORMAT) + "-";
                String maxNo = outboundDao.findMaxNoByPrefix(connection, prefix);
                int next = 1;
                if (maxNo != null) {
                    next = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
                }
                String outboundNo = prefix + String.format("%03d", next);

                OutboundRecord record = new OutboundRecord();
                record.setOutboundNo(outboundNo);
                record.setGoodsId(stock.getGoodsId());
                record.setGoodsNo(stock.getGoodsNo());
                record.setGoodsName(stock.getName());
                record.setUnit(stock.getUnit());
                record.setLocation(stock.getLocation());
                record.setQuantity(quantity);
                record.setTarget(cleanTarget);
                record.setOperator(cleanOperator);
                record.setOutboundTime(now);
                record.setRemark(cleanRemark);

                outboundDao.insert(connection, record);

                int remain = stock.getQuantity() - quantity;
                if (remain == 0) {
                    inventoryDao.deleteStock(connection, inventoryId);
                } else {
                    inventoryDao.updateStock(connection, inventoryId, remain, now);
                }

                connection.commit();
                return record;
            } catch (RuntimeException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(connection, e);
                throw new DataAccessException("出库失败：" + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("出库失败，无法访问数据库：" + e.getMessage(), e);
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
