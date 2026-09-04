package com.rental.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.module.system.entity.DictData;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface DictDataMapper extends BaseMapper<DictData> {
    List<DictData> selectByDictType(@Param("dictType") String dictType);
}
