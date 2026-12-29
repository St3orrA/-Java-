package com.example.wms.service;

import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.InboundDao;
import com.example.wms.dao.InventoryDao;
import com.example.wms.dao.OutboundDao;
import com.example.wms.entity.Goods;
import com.example.wms.exception.BusinessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 货物信息业务层。
 */
public class GoodsService {

    private final GoodsDao goodsDao = new GoodsDao();
    private final InventoryDao inventoryDao = new InventoryDao();
    private final InboundDao inboundDao = new InboundDao();
    private final OutboundDao outboundDao = new OutboundDao();

    public List<Goods> list(String keyword) {
        return goodsDao.search(keyword);
    }

    public void add(Goods goods) {
        cleanAndValidate(goods, null);
        Goods existing = goodsDao.findByGoodsNo(goods.getGoodsNo());
        if (existing != null) {
            throw new BusinessException("货物编号已存在：" + goods.getGoodsNo());
        }
        goodsDao.insert(goods);
    }

    public void update(Goods goods) {
        if (goods == null || goods.getId() <= 0) {
            throw new BusinessException("要编辑的货物不存在。");
        }
        Goods current = goodsDao.findById(goods.getId());
        if (current == null) {
            throw new BusinessException("要编辑的货物不存在，可能已被删除。");
        }
        cleanAndValidate(goods, goods.getId());
        Goods sameNo = goodsDao.findByGoodsNo(goods.getGoodsNo());
        if (sameNo != null && sameNo.getId() != goods.getId()) {
            throw new BusinessException("货物编号已存在：" + goods.getGoodsNo());
        }
        goodsDao.update(goods);
    }

    public void delete(long goodsId) {
        Goods goods = goodsDao.findById(goodsId);
        if (goods == null) {
            throw new BusinessException("要删除的货物不存在，可能已被删除。");
        }
        if (inventoryDao.existsByGoodsId(goodsId)
                || inboundDao.existsByGoodsId(goodsId)
                || outboundDao.existsByGoodsId(goodsId)) {
            throw new BusinessException("货物【" + goods.getGoodsNo() + " " + goods.getName()
                    + "】已有库存或出入库记录，不能删除。");
        }
        goodsDao.delete(goodsId);
    }

    private void cleanAndValidate(Goods goods, Long editingId) {
        if (goods == null) {
            throw new BusinessException("货物信息不能为空。");
        }

        goods.setGoodsNo(required(goods.getGoodsNo(), "货物编号"));
        goods.setName(required(goods.getName(), "货物名称"));
        goods.setCategory(required(goods.getCategory(), "货物类型"));
        goods.setUnit(required(goods.getUnit(), "计量单位"));
        goods.setSpec(normalize(goods.getSpec()));
        goods.setOwner(normalize(goods.getOwner()));
        goods.setRemark(normalize(goods.getRemark()));

        limitLength(goods.getGoodsNo(), 32, "货物编号");
        limitLength(goods.getName(), 100, "货物名称");
        limitLength(goods.getCategory(), 32, "货物类型");
        limitLength(goods.getSpec(), 64, "规格");
        limitLength(goods.getUnit(), 16, "计量单位");
        limitLength(goods.getOwner(), 64, "货主");
        limitLength(goods.getRemark(), 255, "备注");

        BigDecimal weight = goods.getWeight() == null ? BigDecimal.ZERO : goods.getWeight();
        if (weight.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("重量不能小于 0。");
        }
        if (weight.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new BusinessException("重量数值过大，请检查输入。");
        }
        goods.setWeight(weight.setScale(2, RoundingMode.HALF_UP));

        // editingId 目前只用于语义说明；编号唯一性由调用方结合 id 判断
        if (editingId != null && editingId <= 0) {
            throw new BusinessException("货物编号不合法。");
        }
    }

    private String required(String value, String fieldName) {
        String text = normalize(value);
        if (text.isEmpty()) {
            throw new BusinessException(fieldName + "不能为空。");
        }
        return text;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private void limitLength(String value, int max, String fieldName) {
        if (value.length() > max) {
            throw new BusinessException(fieldName + "长度不能超过 " + max + " 个字符。");
        }
    }
}
