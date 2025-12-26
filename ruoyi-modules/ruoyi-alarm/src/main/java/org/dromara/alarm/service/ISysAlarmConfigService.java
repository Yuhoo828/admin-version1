package org.dromara.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.dromara.alarm.domain.SysAlarmConfig;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 告警配置Service接口
 */
public interface ISysAlarmConfigService extends IService<SysAlarmConfig> {

    /**
     * 分页查询告警配置列表（和实现类签名一致）
     */
    TableDataInfo<SysAlarmConfig> queryPage(SysAlarmConfig bo, PageQuery pageQuery);

    /**
     * 根据ID查询告警配置详情（Controller调用，需声明）
     */
    default SysAlarmConfig getConfigById(Long id) {
        // 可选：默认实现（调用MyBatis-Plus原生方法），实现类可覆盖
        return getById(id);
    }

    /**
     * 新增告警配置（处理创建人/创建时间，需声明）
     */
    boolean addConfig(SysAlarmConfig config);

    /**
     * 修改告警配置（处理创建人/创建时间，需声明）
     */
    boolean updateConfig(SysAlarmConfig config);
}
