package com.example.resultmapping.service;

import com.example.resultmapping.dao.UserDao;
import com.example.resultmapping.dto.UserDto;
import com.example.resultmapping.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Override public List<User>    findAll()                                                    { return userDao.findAll(); }
    @Override public List<UserDto> findAllAsDtoByNativeSql()                                    { return userDao.findAllAsDtoByNativeSql(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNativeSql(String d)                   { return userDao.findByDepartmentAsDtoByNativeSql(d); }
    @Override public List<UserDto> findAllAsDtoByNamedNativeQuery()                             { return userDao.findAllAsDtoByNamedNativeQuery(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String d)            { return userDao.findByDepartmentAsDtoByNamedNativeQuery(d); }
    @Override public List<UserDto> findSummaryByNamedNativeQuery()                              { return userDao.findSummaryByNamedNativeQuery(); }
    @Override public List<User>    findAllEntityByNamedNativeQuery()                            { return userDao.findAllEntityByNamedNativeQuery(); }
    @Override public List<UserDto> findAllAsDtoByConstructorExpression()                        { return userDao.findAllAsDtoByConstructorExpression(); }
    @Override public List<UserDto> findByDepartmentAsDtoByConstructorExpression(String d)       { return userDao.findByDepartmentAsDtoByConstructorExpression(d); }
    @Override public List<UserDto> findAllAsDtoByNamedJpqlQuery()                               { return userDao.findAllAsDtoByNamedJpqlQuery(); }
    @Override public List<UserDto> findByDepartmentAsDtoByNamedJpqlQuery(String d)              { return userDao.findByDepartmentAsDtoByNamedJpqlQuery(d); }
}
