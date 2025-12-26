package org.dromara.alarm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.dromara.alarm.domain.SysAlarmConfig;
import org.dromara.alarm.mapper.SysAlarmConfigMapper;
import org.dromara.alarm.service.ISysAlarmConfigService;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class SysAlarmConfigServiceImpl extends ServiceImpl<SysAlarmConfigMapper, SysAlarmConfig>
    implements ISysAlarmConfigService {

    // 定义时间格式化器（支持带时分秒、仅日期两种格式）
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 分页查询告警配置（保留原有逻辑，优化判空+时间容错）
     */
    @Override
    public TableDataInfo<SysAlarmConfig> queryPage(SysAlarmConfig bo, PageQuery pageQuery) {
        // 1. 构建分页对象
        Page<SysAlarmConfig> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());

        // 2. 处理查询参数（优化判空逻辑，统一用StringUtils.hasText）
        String alarmName = bo.getAlarmName();
        alarmName = StringUtils.hasText(alarmName) ? alarmName.trim() : null;

        String createByStr = bo.getCreateByStr();
        createByStr = StringUtils.hasText(createByStr) ? createByStr.trim() : null;

        String applicableDevices = bo.getApplicableDevices();
        applicableDevices = StringUtils.hasText(applicableDevices) ? applicableDevices.trim() : null;

        // 处理创建时间范围：LocalDateTime → Date
        LocalDateTime createTimeStartLdt = parseTime(bo.getCreateTimeStart());
        Date createTimeStart = localDateTimeToDate(createTimeStartLdt); // 转 Date

        LocalDateTime createTimeEndLdt = parseTime(bo.getCreateTimeEnd());
        if (createTimeEndLdt != null && bo.getCreateTimeEnd() != null && bo.getCreateTimeEnd().trim().length() == 10) {
            createTimeEndLdt = createTimeEndLdt.withHour(23).withMinute(59).withSecond(59);
        }
        Date createTimeEnd = localDateTimeToDate(createTimeEndLdt); // 转 Date

        // 4. 构建查询条件（全量判空，避免空指针）
        page = lambdaQuery()
            .select(
                SysAlarmConfig::getId,
                SysAlarmConfig::getTenantId,
                SysAlarmConfig::getAlarmStrategyCode,
                SysAlarmConfig::getAlarmName,
                SysAlarmConfig::getThreshold,
                SysAlarmConfig::getDeviationValue,
                SysAlarmConfig::getApplicableDevices,
                SysAlarmConfig::getStrategyDescription,
                SysAlarmConfig::getCreateByStr,
                SysAlarmConfig::getCreateTime
            )
            // 告警名称模糊查询（优化判空：空串/Null都不查）
            .like(StringUtils.hasText(alarmName), SysAlarmConfig::getAlarmName, alarmName)
            // 阈值精确查询（数值型判Null）
            .eq(bo.getThreshold() != null, SysAlarmConfig::getThreshold, bo.getThreshold())
            // 设备编号模糊查询
            .like(StringUtils.hasText(applicableDevices), SysAlarmConfig::getApplicableDevices, applicableDevices)
            // 创建人模糊查询
            .like(StringUtils.hasText(createByStr), SysAlarmConfig::getCreateByStr, createByStr)
            // 创建时间范围查询
            .ge(createTimeStart != null, SysAlarmConfig::getCreateTime, createTimeStart)
            .le(createTimeEnd != null, SysAlarmConfig::getCreateTime, createTimeEnd)
            // 排序
            .orderByDesc(SysAlarmConfig::getId)
            .page(page);

        // 5. 返回分页结果
        return new TableDataInfo<>(page.getRecords(), page.getTotal());
    }

    /**
     * 显式实现getConfigById（覆盖接口默认实现，方便后续扩展）
     */
    @Override
    public SysAlarmConfig getConfigById(Long id) {
        // 调用MyBatis-Plus原生方法，根据ID查询完整数据
        return this.getById(id);
    }

    // 新增：LocalDateTime 转 Date 工具方法
    private Date localDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        // 转换为 Date（默认系统时区）
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 新增告警配置（处理用户输入的创建人、选择的创建时间）
     */
    @Override
    public boolean addConfig(SysAlarmConfig config) {
        // 1. 处理用户输入的创建人（去空格）
        if (StringUtils.hasText(config.getCreateByStr())) {
            config.setCreateByStr(config.getCreateByStr().trim());
        }

        // 2. 处理用户选择的创建时间（前端传createTimeStr → 解析为LocalDateTime）
        String createTimeStr = config.getCreateTimeStr();
        LocalDateTime localDateTime = parseTime(createTimeStr);
        if (localDateTime != null) {
            config.setCreateTime(localDateTimeToDate(localDateTime)); // 转 Date 后赋值
        }

        // 3. 保存到数据库
        return this.save(config);
    }

    /**
     * 修改告警配置（支持修改创建人、创建时间，校验ID非空）
     */
    @Override
    public boolean updateConfig(SysAlarmConfig config) {
        // 关键：校验ID不能为空（避免无效更新）
        if (config.getId() == null) {
            throw new IllegalArgumentException("修改告警配置必须传入ID！");
        }

        // 1. 处理创建人修改（去空格）
        if (StringUtils.hasText(config.getCreateByStr())) {
            config.setCreateByStr(config.getCreateByStr().trim());
        }

        // 2. 处理创建时间修改
        String createTimeStr = config.getCreateTimeStr();
        LocalDateTime localDateTime = parseTime(createTimeStr);
        if (localDateTime != null) {
            config.setCreateTime(localDateTimeToDate(localDateTime)); // 转 Date 后赋值
        }

        // 3. 根据ID更新数据库
        return this.updateById(config);
    }

    /**
     * 时间字符串解析工具（兼容 YYYY-MM-DD HH:mm:ss 和 YYYY-MM-DD 格式）
     */
    private LocalDateTime parseTime(String timeStr) {
        if (!StringUtils.hasText(timeStr)) {
            return null;
        }
        try {
            // 先尝试解析带时分秒的格式
            return LocalDateTime.parse(timeStr.trim(), DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e1) {
            try {
                // 再尝试解析仅日期的格式
                return LocalDateTime.parse(timeStr.trim(), DATE_FORMATTER);
            } catch (DateTimeParseException e2) {
                // 解析失败返回Null（前端可捕获并提示格式错误）
                return null;
            }
        }
    }
}
