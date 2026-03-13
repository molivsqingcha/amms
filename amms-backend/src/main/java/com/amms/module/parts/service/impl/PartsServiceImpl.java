package com.amms.module.parts.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.parts.entity.Parts;
import com.amms.module.parts.entity.PartsLog;
import com.amms.module.parts.mapper.PartsLogMapper;
import com.amms.module.parts.mapper.PartsMapper;
import com.amms.module.parts.service.PartsService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PartsServiceImpl implements PartsService {

    private final PartsMapper partsMapper;
    private final PartsLogMapper partsLogMapper;

    @Override
    public IPage<Parts> getPage(Integer page, Integer size, String partsName) {
        Page<Parts> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Parts> wrapper = new LambdaQueryWrapper<Parts>()
                .eq(Parts::getDeleted, 0)
                .like(StringUtils.hasText(partsName), Parts::getPartsName, partsName)
                .orderByDesc(Parts::getCreateTime);
        return partsMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public void create(Parts parts) {
        if (parts.getStock() == null) {
            parts.setStock(0);
        }
        parts.setDeleted(0);
        partsMapper.insert(parts);
    }

    @Override
    public void update(Parts parts) {
        Parts existing = partsMapper.selectById(parts.getId());
        if (existing == null) {
            throw new BizException("配件不存在");
        }
        // 不允许通过更新接口修改库存（使用入库/出库接口）
        parts.setStock(null);
        partsMapper.updateById(parts);
    }

    @Override
    public void delete(Long id) {
        Parts parts = partsMapper.selectById(id);
        if (parts == null) {
            throw new BizException("配件不存在");
        }
        Parts update = new Parts();
        update.setId(id);
        update.setDeleted(1);
        partsMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockIn(Long id, Map<String, Object> params) {
        Parts parts = partsMapper.selectById(id);
        if (parts == null) {
            throw new BizException("配件不存在");
        }

        int quantity = ((Number) params.get("quantity")).intValue();
        if (quantity <= 0) {
            throw new BizException("入库数量必须大于0");
        }

        // 更新库存
        Parts update = new Parts();
        update.setId(id);
        update.setStock(parts.getStock() + quantity);
        partsMapper.updateById(update);

        // 记录日志
        PartsLog log = new PartsLog();
        log.setPartsId(id);
        log.setOpType("IN");
        log.setQuantity(quantity);
        log.setOperatorId(SecurityUtil.getCurrentUserId());
        if (params.containsKey("remark")) {
            log.setRemark((String) params.get("remark"));
        }
        if (params.containsKey("repairId") && params.get("repairId") != null) {
            log.setRepairId(Long.valueOf(params.get("repairId").toString()));
        }
        partsLogMapper.insert(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockOut(Long id, Map<String, Object> params) {
        Parts parts = partsMapper.selectById(id);
        if (parts == null) {
            throw new BizException("配件不存在");
        }

        int quantity = ((Number) params.get("quantity")).intValue();
        if (quantity <= 0) {
            throw new BizException("出库数量必须大于0");
        }
        if (parts.getStock() < quantity) {
            throw new BizException("库存不足，当前库存：" + parts.getStock());
        }

        // 更新库存
        Parts update = new Parts();
        update.setId(id);
        update.setStock(parts.getStock() - quantity);
        partsMapper.updateById(update);

        // 记录日志
        PartsLog log = new PartsLog();
        log.setPartsId(id);
        log.setOpType("OUT");
        log.setQuantity(quantity);
        log.setOperatorId(SecurityUtil.getCurrentUserId());
        if (params.containsKey("remark")) {
            log.setRemark((String) params.get("remark"));
        }
        if (params.containsKey("repairId") && params.get("repairId") != null) {
            log.setRepairId(Long.valueOf(params.get("repairId").toString()));
        }
        partsLogMapper.insert(log);
    }
}
