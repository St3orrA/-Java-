package com.example.wms.dao;

import com.example.wms.entity.Goods;
import com.example.wms.exception.DataAccessException;
import com.example.wms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 货物信息数据访问对象。
 */
public class GoodsDao {

    private static final String SELECT_COLUMNS =
            "SELECT g.id, g.goods_no, g.name, g.category, g.spec, g.unit, g.weight, g.owner, g.remark, " +
            "g.created_at, g.updated_at, " +
            "(SELECT COALESCE(SUM(i.quantity), 0) FROM inventory i WHERE i.goods_id = g.id) AS stock " +
            "FROM goods g ";

    public List<Goods> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String sql = SELECT_COLUMNS +
                "WHERE (? = '' OR g.goods_no LIKE ? OR g.name LIKE ? OR g.category LIKE ? OR g.owner LIKE ?) " +
                "ORDER BY g.goods_no";

        List<Goods> list = new ArrayList<>();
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
            throw new DataAccessException("查询货物信息失败：" + e.getMessage(), e);
        }
        return list;
    }

    public Goods findById(long id) {
        String sql = SELECT_COLUMNS + "WHERE g.id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询货物信息失败：" + e.getMessage(), e);
        }
    }

    public Goods findByGoodsNo(String goodsNo) {
        String sql = SELECT_COLUMNS + "WHERE g.goods_no = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, goodsNo);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询货物编号失败：" + e.getMessage(), e);
        }
    }

    public long insert(Goods goods) {
        String sql = "INSERT INTO goods (goods_no, name, category, spec, unit, weight, owner, remark) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, goods.getGoodsNo());
            statement.setString(2, goods.getName());
            statement.setString(3, goods.getCategory());
            statement.setString(4, goods.getSpec());
            statement.setString(5, goods.getUnit());
            statement.setBigDecimal(6, goods.getWeight());
            statement.setString(7, goods.getOwner());
            statement.setString(8, goods.getRemark());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    goods.setId(keys.getLong(1));
                    return goods.getId();
                }
            }
            throw new DataAccessException("新增货物失败：未能获取新增货物的主键。");
        } catch (SQLException e) {
            throw new DataAccessException("新增货物失败：" + e.getMessage(), e);
        }
    }

    public void update(Goods goods) {
        String sql = "UPDATE goods SET goods_no = ?, name = ?, category = ?, spec = ?, unit = ?, " +
                "weight = ?, owner = ?, remark = ? WHERE id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, goods.getGoodsNo());
            statement.setString(2, goods.getName());
            statement.setString(3, goods.getCategory());
            statement.setString(4, goods.getSpec());
            statement.setString(5, goods.getUnit());
            statement.setBigDecimal(6, goods.getWeight());
            statement.setString(7, goods.getOwner());
            statement.setString(8, goods.getRemark());
            statement.setLong(9, goods.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("修改货物信息失败：" + e.getMessage(), e);
        }
    }

    public void delete(long id) {
        String sql = "DELETE FROM goods WHERE id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("删除货物失败：" + e.getMessage(), e);
        }
    }

    private Goods map(ResultSet rs) throws SQLException {
        Goods goods = new Goods();
        goods.setId(rs.getLong("id"));
        goods.setGoodsNo(rs.getString("goods_no"));
        goods.setName(rs.getString("name"));
        goods.setCategory(rs.getString("category"));
        goods.setSpec(rs.getString("spec"));
        goods.setUnit(rs.getString("unit"));
        goods.setWeight(rs.getBigDecimal("weight"));
        goods.setOwner(rs.getString("owner"));
        goods.setRemark(rs.getString("remark"));
        goods.setCreatedAt(rs.getObject("created_at", java.time.LocalDateTime.class));
        goods.setUpdatedAt(rs.getObject("updated_at", java.time.LocalDateTime.class));
        goods.setStock(rs.getInt("stock"));
        return goods;
    }
}
