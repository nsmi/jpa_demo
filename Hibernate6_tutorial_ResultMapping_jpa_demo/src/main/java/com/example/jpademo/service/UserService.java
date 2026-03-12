package com.example.jpademo.service;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

import java.util.List;

public interface UserService {
    void          initTestData();
    List<User>    findAllEntity();
    List<UserDto> findAllAsDtoByConstructorExpr();
    List<UserDto> findByDepartmentAsDtoByConstructorExpr(String department);
    List<UserDto> findAllAsDtoByNativeSql();
    List<UserDto> findByDepartmentAsDtoByNativeSql(String department);
    List<UserDto> findSummaryAsDtoByNativeSql();
    List<User>    findAllEntityByNativeSql();
    List<UserDto> findAllAsDtoByNamedQuery();
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);
    List<UserDto> findAllAsDtoByNamedNativeQuery();
    List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department);
    List<UserDto> findSummaryAsDtoByNamedNativeQuery();
    List<User>    findAllEntityByNamedNativeQuery();
}
