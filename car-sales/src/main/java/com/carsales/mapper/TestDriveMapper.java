package com.carsales.mapper;

import com.carsales.entity.TestDrive;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TestDriveMapper {

    /** 新增预约 */
    int insert(TestDrive testDrive);
}
