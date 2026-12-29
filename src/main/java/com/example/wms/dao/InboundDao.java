package com.example.wms.dao;

import com.example.wms.entity.InboundRecord;
import com.example.wms.exception.DataAccessException;
import com.example.wms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 入库记录数据访问对象。
 */
public class InboundDao {

    public List<InboundRecord> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String sql = "SELECT r.id, r.inbound_no, r.goods_id, g.goods_no, g.name AS goods_name, g.unit, " +
                "r.location, r.quantity, r.source, r.operator, r.inbound_time, r.remark " +
                "FROM inbound_record r JOIN goods g ON g.id = r.goods_id " +
                "WHERE (? = '' OR r.inbound_no LIKE ? OR g.goods_no LIKE ? OR g.name LIKE ? OR r.source LIKE ?) " +
                "ORDER BY r.inbound_time DESC, r.id DESC";

        List<InboundRecord> list = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kw);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            statement.setString(5, like);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询入库记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 查询指定前缀下最大的入库单号，用于生成当天的下一个流水号。
     */
    public String findMaxNoByPrefix(Connection connection, String prefix) {
        String sql = "SELECT inbound_no FROM inbound_record WHERE inbound_no LIKE ? ORDER BY inbound_no DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, prefix + "%");
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("生成入库单号失败：" + e.getMessage(), e);
        }
    }

    public void insert(Connection connection, InboundRecord record) {
        String sql = "INSERT INTO inbound_record " +
                "(inbound_no, goods_id, location, quantity, source, operator, inbound_time, remark) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.getInboundNo());
            statement.setLong(2, record.getGoodsId());
            statement.setString(3, record.getLocation());
            statement.setInt(4, record.getQuantity());
            statement.setString(5, record.getSource());
            statement.setString(6, record.getOperator());
            statement.setObject(7, record.getInboundTime());
            statement.setString(8, record.getRemark());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("写入入库记录失败：" + e.getMessage(), e);
        }
    }

    public boolean existsByGoodsId(long goodsId) {
        String sql = "SELECT COUNT(*) FROM inbound_record WHERE goods_id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, goodsId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("检查货物入库引用失败：" + e.getMessage(), e);
        }
    }

    private InboundRecord map(ResultSet rs) throws SQLException {
        InboundRecord record = new InboundRecord();
        record.setId(rs.getLong("id"));
        record.setInboundNo(rs.getString("inbound_no"));
        record.setGoodsId(rs.getLong("goods_id"));
        record.setGoodsNo(rs.getString("goods_no"));
        record.setGoodsName(rs.getString("goods_name"));
        record.setUnit(rs.getString("unit"));
        record.setLocation(rs.getString("location"));
        record.setQuantity(rs.getInt("quantity"));
        record.setSource(rs.getString("source"));
        record.setOperator(rs.getString("operator"));
        record.setInboundTime(rs.getObject("inbound_time", LocalDateTime.class));
        record.setRemark(rs.getString("remark"));
        return record;
    }
}
