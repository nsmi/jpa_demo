package com.example.resultmapping.service;

import com.example.resultmapping.dto.UserDto;
import com.example.resultmapping.entity.User;

import java.util.List;

public interface UserService {
    void initTestData();
    List<User>    findAll();
    List<UserDto> findAllAsDtoByNativeSql();
    List<UserDto> findByDepartmentAsDtoByNativeSql(String department);
    List<UserDto> findAllAsDtoByNamedNativeQuery();
    List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department);
    List<UserDto> findSummaryByNamedNativeQuery();
    List<User>    findAllEntityByNamedNativeQuery();
    List<UserDto> findAllAsDtoByConstructorExpression();
    List<UserDto> findByDepartmentAsDtoByConstructorExpression(String department);
    List<UserDto> findAllAsDtoByNamedJpqlQuery();
    List<UserDto> findByDepartmentAsDtoByNamedJpqlQuery(String department);
}
