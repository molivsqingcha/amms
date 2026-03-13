package com.amms.module.machine.controller;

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

    @PostMapping
    public R<Void> create(@RequestBody Machine machine) {
        machineService.save(machine);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Machine machine) {
        machine.setId(id);
        machineService.update(machine);
        return R.ok();
    }

    @PutMapping("/{id}/scrap")
    public R<Void> scrap(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        machineService.scrap(id, reason);
        return R.ok();
    }

    @PostMapping("/upload-image")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = machineService.uploadImage(file);
        return R.ok(url);
    }
}
