package com.amms.module.machine.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.machine.service.MachineService;
import com.amms.utils.MinioUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MachineServiceImpl implements MachineService {

    private final MachineMapper machineMapper;
    private final MinioUtil minioUtil;

    @Override
    public IPage<Machine> getPage(Integer page, Integer size, String machineName, String status) {
        Page<Machine> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Machine> wrapper = new LambdaQueryWrapper<Machine>()
                .eq(Machine::getDeleted, 0)
                .like(StringUtils.hasText(machineName), Machine::getMachineName, machineName)
                .eq(StringUtils.hasText(status), Machine::getStatus, status)
                .orderByDesc(Machine::getCreateTime);
        return machineMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public List<Machine> getAll() {
        return machineMapper.selectList(
                new LambdaQueryWrapper<Machine>()
                        .eq(Machine::getDeleted, 0)
                        .ne(Machine::getStatus, "SCRAPPED")
                        .orderByDesc(Machine::getCreateTime)
                        .orderByDesc(Machine::getId)
        );
    }

    @Override
    public Machine getById(Long id) {
        Machine machine = machineMapper.selectById(id);
        if (machine == null) {
            throw new BizException("农机不存在");
        }
        return machine;
    }

    @Override
    public void save(Machine machine) {
        // 自动生成机器编号 M000001
        String machineNo = generateMachineNo();
        machine.setMachineNo(machineNo);

        // 设置默认值
        if (!StringUtils.hasText(machine.getStatus())) {
            machine.setStatus("IDLE");
        }
        if (machine.getTotalHours() == null) {
            machine.setTotalHours(BigDecimal.ZERO);
        }
        if (machine.getMaintainThreshold() == null) {
            machine.setMaintainThreshold(200);
        }
        machine.setDeleted(0);
        machineMapper.insert(machine);
    }

    @Override
    public void update(Machine machine) {
        Machine existing = machineMapper.selectById(machine.getId());
        if (existing == null) {
            throw new BizException("农机不存在");
        }
        // 不允许修改编号和状态（状态通过专门接口修改）
        machine.setMachineNo(null);
        machineMapper.updateById(machine);
    }

    @Override
    public void scrap(Long id, String reason) {
        Machine machine = machineMapper.selectById(id);
        if (machine == null) {
            throw new BizException("农机不存在");
        }
        if ("SCRAPPED".equals(machine.getStatus())) {
            throw new BizException("农机已报废");
        }
        Machine update = new Machine();
        update.setId(id);
        update.setStatus("SCRAPPED");
        update.setScrapReason(reason);
        machineMapper.updateById(update);
    }

    @Override
    public void delete(Long id) {
        Machine machine = machineMapper.selectById(id);
        if (machine == null) {
            throw new BizException("农机不存在");
        }
        machineMapper.deleteById(id);
    }

    @Override
    public String uploadImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BizException("只支持上传图片文件");
        }
        return minioUtil.uploadFile(file, "machines");
    }

    private String generateMachineNo() {
        // 查询当前最大 ID 生成编号（包括已删除的数据）
        Long maxId = machineMapper.selectMaxId();
        return String.format("M%06d", maxId == null ? 1 : maxId + 1);
    }
}
