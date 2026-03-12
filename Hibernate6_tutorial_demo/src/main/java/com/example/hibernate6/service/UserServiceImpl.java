package com.example.hibernate6.service;

import com.example.hibernate6.dao.UserDao;
import com.example.hibernate6.dto.UserDto;
import com.example.hibernate6.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ============================================================
 * UserServiceImpl - サービス実装クラス（Hibernate 6 版）
 * ============================================================
 * @Transactional の動作は Hibernate 4 版と同様。
 * Spring Boot 3 では JpaTransactionManager が自動で設定されるため
 * applicationContext.xml での手動定義は不要。
 * ============================================================
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Override
    public void initTestData() {
        userDao.save(new User("山田 太郎",   "yamada@example.com",     30, "開発部"));
        userDao.save(new User("鈴木 花子",   "suzuki@example.com",     25, "営業部"));
        userDao.save(new User("田中 次郎",   "tanaka@example.com",     35, "開発部"));
        userDao.save(new User("佐藤 美咲",   "sato@example.com",       28, "人事部"));
        userDao.save(new User("高橋 健一",   "takahashi@example.com",  42, "開発部"));
        userDao.save(new User("渡辺 由美",   "watanabe@example.com",   31, "営業部"));
    }

    @Override
    public List<User> findAll()                                        { return userDao.findAll(); }

    @Override
    public List<UserDto> findAllAsDto()                                { return userDao.findAllAsDto(); }

    @Override
    public List<UserDto> findByDepartmentAsDto(String department)      { return userDao.findByDepartmentAsDto(department); }

    @Override
    public List<UserDto> findAllAsDtoByNativeSql()                     { return userDao.findAllAsDtoByNativeSql(); }

    @Override
    public List<UserDto> findAllAsDtoByNamedQuery()                    { return userDao.findAllAsDtoByNamedQuery(); }

    @Override
    public List<UserDto> findByDepartmentAsDtoByNamedQuery(String dep) { return userDao.findByDepartmentAsDtoByNamedQuery(dep); }
}
