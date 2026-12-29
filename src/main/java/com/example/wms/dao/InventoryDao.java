package com.example.wms.dao;

import com.example.wms.entity.InventoryItem;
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
 * 库存数据访问对象。
 * 入库和出库会在事务中调用 Connection 参数版本的方法。
 */
public class InventoryDao {

    private static final String SELECT_COLUMNS =
            "SELECT i.id, i.goods_id, g.goods_no, g.name, g.unit, i.location, i.quantity, i.updated_at " +
            "FROM inventory i JOIN goods g ON g.id = i.goods_id ";

    public List<InventoryItem> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String sql = SELECT_COLUMNS +
                "WHERE i.quantity > 0 AND (? = '' OR g.goods_no LIKE ? OR g.name LIKE ? OR i.location LIKE ?) " +
                "ORDER BY g.goods_no, i.location";

        List<InventoryItem> list = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kw);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询库存失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 在出库事务中锁定库存行，防止并发修改。必须在事务中调用。
     */
    public InventoryItem lockById(Connection connection, long id) {
        String sql = SELECT_COLUMNS + "WHERE i.id = ? AND i.quantity > 0 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("锁定库存记录失败：" + e.getMessage(), e);
        }
    }

    /**
     * 入库：如果该货物在该库位已经有库存，则累加数量；否则新增一条库存。
     */
    public void addStock(Connection connection, long goodsId, String location, int quantity, LocalDateTime now) {
        String sql = "INSERT INTO inventory (goods_id, location, quantity, updated_at) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = quantity + ?, updated_at = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, goodsId);
            statement.setString(2, location);
            statement.setInt(3, quantity);
            statement.setObject(4, now);
            statement.setInt(5, quantity);
            statement.setObject(6, now);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("增加库存失败：" + e.getMessage(), e);
        }
    }

    public void updateStock(Connection connection, long id, int quantity, LocalDateTime now) {
        String sql = "UPDATE inventory SET quantity = ?, updated_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setObject(2, now);
            statement.setLong(3, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("更新库存失败：" + e.getMessage(), e);
        }
    }

    public void deleteStock(Connection connection, long id) {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("删除零库存记录失败：" + e.getMessage(), e);
        }
    }

    public boolean existsByGoodsId(long goodsId) {
        String sql = "SELECT COUNT(*) FROM inventory WHERE goods_id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, goodsId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("检查货物库存引用失败：" + e.getMessage(), e);
        }
    }

    private InventoryItem map(ResultSet rs) throws SQLException {
        InventoryItem item = new InventoryItem();
        item.setId(rs.getLong("id"));
        item.setGoodsId(rs.getLong("goods_id"));
        item.setGoodsNo(rs.getString("goods_no"));
        item.setName(rs.getString("name"));
        item.setUnit(rs.getString("unit"));
        item.setLocation(rs.getString("location"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return item;
    }
}
