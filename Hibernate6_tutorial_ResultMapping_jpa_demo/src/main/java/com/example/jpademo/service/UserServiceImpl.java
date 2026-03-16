package com.example.jpademo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.jpademo.dao.UserDao;
import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Override
    public void initTestData() {
        userDao.save(new User("山田 太郎",  "yamada@example.com",    30, "開発部"));
        userDao.save(new User("鈴木 花子",  "suzuki@example.com",    25, "営業部"));
        userDao.save(new User("田中 次郎",  "tanaka@example.com",    35, "開発部"));
        userDao.save(new User("佐藤 美咲",  "sato@example.com",      28, "人事部"));
        userDao.save(new User("高橋 健一",  "takahashi@example.com", 42, "開発部"));
        userDao.save(new User("渡辺 由美",  "watanabe@example.com",  31, "営業部"));
    }

    @Override public List<User>    findAllEntity()                                                { return userDao.findAllEntity(); }
    @Override public List<UserDto> findAllAsDtoByConstructorExpr()                                { return userDao.findAllAsDtoByConstructorExpr(); }
    @Override public List<UserDto> findByDepartmentAsDtoByConstructorExpr(String d)              { return userDao.findByDepartmentAsDtoByConstructorExpr(d); }
    @Override public List<UserDto> findAllAsDtoByNativeSql()                                      { return userDao.findAllAsDtoByNativeSql(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNativeSql(String d)                    { return userDao.findByDepartmentAsDtoByNativeSql(d); }
    @Override public List<UserDto> findSummaryAsDtoByNativeSql()                                  { return userDao.findSummaryAsDtoByNativeSql(); }
    @Override public List<User>    findAllEntityByNativeSql()                                     { return userDao.findAllEntityByNativeSql(); }
    @Override public List<UserDto> findAllAsDtoByNamedQuery()                                     { return userDao.findAllAsDtoByNamedQuery(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNamedQuery(String d)                   { return userDao.findByDepartmentAsDtoByNamedQuery(d); }
    @Override public List<UserDto> findAllAsDtoByNamedNativeQuery()                               { return userDao.findAllAsDtoByNamedNativeQuery(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String d)             { return userDao.findByDepartmentAsDtoByNamedNativeQuery(d); }
    @Override public List<UserDto> findSummaryAsDtoByNamedNativeQuery()                           { return userDao.findSummaryAsDtoByNamedNativeQuery(); }
    @Override public List<User>    findAllEntityByNamedNativeQuery()                              { return userDao.findAllEntityByNamedNativeQuery(); }
    @Override public List<UserDto> findAllWithExtraColumns_NativeSqlMapping()                     { return userDao.findAllWithExtraColumns_NativeSqlMapping(); }
    @Override public List<User>    findAllWithExtraColumns_EntityClass()                          { return userDao.findAllWithExtraColumns_EntityClass(); }
    @Override public List<User>    findAllWithMissingPrimaryKey()                                 { return userDao.findAllWithMissingPrimaryKey(); }
    @Override public List<UserDto> findAllWithExtraColumns_NamedNativeQuery()                     { return userDao.findAllWithExtraColumns_NamedNativeQuery(); }
    @Override public List<User> findAllWithMissingEmailColumn_NamedNativeQuery()               { return userDao.findAllWithMissingEmailColumn_NamedNativeQuery(); }
}
