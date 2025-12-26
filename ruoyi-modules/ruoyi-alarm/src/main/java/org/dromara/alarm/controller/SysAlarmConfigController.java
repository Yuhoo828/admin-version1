package org.dromara.alarm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.alarm.domain.SysAlarmConfig;
import org.dromara.alarm.service.ISysAlarmConfigService;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 告警配置控制器（适配前端修改/新增/删除逻辑）
 */
@RestController
@RequestMapping("/alarm/config")
@RequiredArgsConstructor
public class SysAlarmConfigController {

    private final ISysAlarmConfigService configService;

    /**
     * 分页查询告警配置列表
     * 前端调用：GET /alarm/config/list
     */
    @GetMapping("/list")
    @SaCheckPermission("alarm:config:list")
    public TableDataInfo<SysAlarmConfig> list(SysAlarmConfig bo, PageQuery pageQuery) {
        return configService.queryPage(bo, pageQuery);
    }

    /**
     * 根据ID查询告警配置详情（用于编辑/查看回显）
     * 前端调用：GET /alarm/config/{id}
     */
    @GetMapping("/{id}")
    @SaCheckPermission("alarm:config:query")
    public R<SysAlarmConfig> getInfo(@PathVariable Long id) {
        SysAlarmConfig config = configService.getConfigById(id);
        return R.ok(config);
    }

    /**
     * 新增告警配置
     * 前端调用：POST /alarm/config
     */
    @PostMapping
    @SaCheckPermission("alarm:config:add")
    public R<Boolean> add(@Validated @RequestBody SysAlarmConfig config) {
        boolean success = configService.addConfig(config);
        return success ? R.ok(true) : R.fail("新增告警配置失败！");
    }

    /**
     * 修改告警配置
     * 前端调用：PUT /alarm/config
     */
    @PutMapping
    @SaCheckPermission("alarm:config:edit")
    public R<Boolean> edit(@Validated @RequestBody SysAlarmConfig config) {
        if (config.getId() == null) {
            return R.fail("修改告警配置必须传入ID！");
        }
        boolean success = configService.updateConfig(config);
        return success ? R.ok(true) : R.fail("修改告警配置失败！");
    }

    /**
     * 批量删除告警配置（核心优化：解析逗号分隔的ID字符串）
     * 前端调用：DELETE /alarm/config/1,2,3（ID用逗号分隔）
     */
    @DeleteMapping("/{idsStr}") // 改为接收字符串参数名，便于解析
    @SaCheckPermission("alarm:config:remove")
    public R<Boolean> remove(@PathVariable String idsStr) {
        try {
            // 步骤1：将逗号分隔的字符串解析为List<Long>
            List<Long> ids = Arrays.stream(idsStr.split(","))
                .map(Long::parseLong) // 转为Long类型
                .collect(Collectors.toList());

            // 步骤2：参数校验（防止空ID）
            if (ids.isEmpty()) {
                return R.fail("删除失败：请选择要删除的告警配置！");
            }

            // 步骤3：调用MyBatis-Plus批量删除
            boolean success = configService.removeByIds(ids);

            // 步骤4：返回友好提示（适配前端解析逻辑）
            if (success) {
                return R.ok("删除告警配置成功！", true);
            } else {
                return R.fail("删除告警配置失败！");
            }
        } catch (NumberFormatException e) {
            // 处理ID格式错误（如传入非数字）
            return R.fail("删除失败：ID格式错误，请传入数字！");
        } catch (Exception e) {
            // 兜底异常处理（如外键关联、数据库异常等）
            e.printStackTrace(); // 生产环境建议用日志框架
            return R.fail("删除告警配置时发生异常，请联系管理员！");
        }
    }
}
