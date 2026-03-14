package com.amms.module.machine.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.amms.common.result.R;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.service.MachineService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
public class MachineController {

    private final MachineService machineService;

    // 获取所有可用农机（用于下拉选择）
    @GetMapping("/all")
    public R<java.util.List<Machine>> getAll() {
        return R.ok(machineService.getAll());
    }

    // 所有登录用户均可查询农机列表
    @GetMapping
    public R<IPage<Machine>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String machineName,
            @RequestParam(required = false) String status) {
        IPage<Machine> result = machineService.getPage(page, size, machineName, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<Machine> getById(@PathVariable Long id) {
        Machine machine = machineService.getById(id);
        return R.ok(machine);
    }

    // 农机档案增删改：仅 ADMIN / ASSET_MANAGER
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PostMapping
    public R<Void> create(@RequestBody Machine machine) {
        machineService.save(machine);
        return R.ok();
    }

    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Machine machine) {
        machine.setId(id);
        machineService.update(machine);
        return R.ok();
    }

    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}/scrap")
    public R<Void> scrap(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        machineService.scrap(id, reason);
        return R.ok();
    }

    @SaCheckRole(value = {"ADMIN"})
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        machineService.delete(id);
        return R.ok();
    }

    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PostMapping("/upload-image")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = machineService.uploadImage(file);
        return R.ok(url);
    }
}
