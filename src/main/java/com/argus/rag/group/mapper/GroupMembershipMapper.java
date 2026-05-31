package com.argus.rag.group.mapper;

import com.argus.rag.group.model.entity.Group;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 群组 Mapper（精简版 — 仅保留 rag-core 需要的默认数据初始化操作）。
 */
@Mapper
public interface GroupMembershipMapper extends BaseMapper<Group> {

    /** 插入群组并返回自增主键 */
    Long insertGroupReturningId(@Param("groupCode") String groupCode,
                                @Param("groupName") String groupName,
                                @Param("description") String description,
                                @Param("ownerUserId") Long ownerUserId,
                                @Param("status") String status);

    /** 插入成员关系记录 */
    int insertMembership(@Param("groupId") Long groupId,
                         @Param("userId") Long userId,
                         @Param("role") String role);
}
