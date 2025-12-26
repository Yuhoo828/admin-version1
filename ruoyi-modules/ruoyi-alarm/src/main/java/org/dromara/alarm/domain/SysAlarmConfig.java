package org.dromara.alarm.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date; // 改回 Date 类型

@Data
@TableName("sys_alarm_config")
public class SysAlarmConfig extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID（映射数据库字段：tenant_id）
     * 加默认值"000000"适配多租户逻辑，避免插入时字段为空
     */
    @TableField("tenant_id")
    private String tenantId = "000000";

    /**
     * 告警策略编码（映射数据库字段：policy_code）
     * 对应前端传的alarmStrategyCode参数
     */
    @TableField("policy_code")
    private String alarmStrategyCode;

    /**
     * 告警名称 → 映射数据库policy_name
     * 对应前端传的alarmStrategyName
     */
    @TableField("policy_name")
    private String alarmName;

    /**
     * 阈值 → 映射数据库temp_threshold
     * 对应前端传的temperatureThreshold
     */
    @TableField("temp_threshold")
    private Integer threshold;

    /**
     * 偏差值（数据库字段：offset_value）
     * 改为String类型，适配前端输入“±3”等非纯数字场景
     */
    @TableField("offset_value")
    private String deviationValue; // 原Integer → 改为String

    /**
     * 适用设备（数据库字段：devices）
     * 对应前端传的applicableDevices
     */
    @TableField("devices")
    private String applicableDevices;

    /**
     * 策略描述（数据库字段：description）
     * 对应前端传的strategyDescription
     */
    @TableField("description")
    private String strategyDescription;

    /**
     * 创建部门（数据库无此字段，仅内存使用）
     * 标记exist=false，避免MyBatis-Plus参与数据库交互
     */
    @TableField(exist = false)
    private Long createDept;

    /**
     * 记录的创建时间（映射数据库create_time字段，用户手动选择）
     */
    // 数据库级创建时间（适配父类 Date 类型）
    @TableField("create_time")
    private Date createTime; // 从 LocalDateTime 改回 Date

    // ===================== 新增：查询专用参数（非数据库字段） =====================
    /**
     * 创建时间开始（前端传的时间范围起始值，格式：YYYY-MM-DD HH:mm:ss）
     * 非数据库字段，仅用于接收查询参数
     */
    @TableField(exist = false)
    private String createTimeStart;

    /**
     * 创建时间结束（前端传的时间范围结束值，格式：YYYY-MM-DD HH:mm:ss）
     * 非数据库字段，仅用于接收查询参数
     */
    @TableField(exist = false)
    private String createTimeEnd;

    // ========== 核心1：子类自定义 String 类型字段，映射数据库 create_by（VARCHAR） ==========
    @TableField("create_by") // 注解只加在字段上！映射数据库的 create_by 字段
    private String createByStr; // 改名，避免和父类的 Long 类型 createBy 冲突

    // ========== 核心2：重新声明父类的 Long 类型 createBy 字段，标记为非数据库字段 ==========
    @TableField(exist = false) // 注解加在字段上！让 MyBatis-Plus 忽略这个字段
    private Long createBy; // 重新声明父类的 createBy，覆盖父类字段的注解

    // ========== 核心3：覆盖父类的 getCreateBy 方法（仅逻辑屏蔽，无注解） ==========
    @Override
    public Long getCreateBy() {
        return null; // 屏蔽父类字段的值，避免类型冲突
    }

    // ========== 核心4：覆盖父类的 setCreateBy 方法（空实现，避免干扰） ==========
    @Override
    public void setCreateBy(Long createBy) {
        // 空实现，忽略父类的 Long 类型赋值，不影响子类的 createByStr
    }

    // ========== 新增：接收前端创建时间的临时字段 ==========
    @TableField(exist = false) // 非数据库字段，仅用于新增/编辑接收值
    private String createTimeStr; // 前端传递的创建时间字符串（格式：YYYY-MM-DD HH:mm:ss）
}
