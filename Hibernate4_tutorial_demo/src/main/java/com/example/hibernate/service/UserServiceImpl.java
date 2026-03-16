package com.example.hibernate.service;

import com.example.hibernate.dao.UserDao;
import com.example.hibernate.dto.UserDto;
import com.example.hibernate.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ============================================================
 * UserServiceImpl - サービス実装クラス
 * ============================================================
 * 役割:
 *   UserDao を呼び出してデータを取得するビジネスロジック層。
 *
 * @Service アノテーション:
 *   @Component の特殊版（Service層に使用する）
 *   Springが自動検出してBeanとして登録する。
 *
 * @Transactional アノテーション（重要）:
 *   このアノテーションが付いたメソッドが呼ばれると
 *   Spring の HibernateTransactionManager が自動で:
 *     1. SessionFactory.openSession() でセッションを開く
 *     2. beginTransaction() でトランザクション開始
 *     3. メソッド正常終了 → commit() + Session.close()
 *     4. 例外発生        → rollback() + Session.close()
 *
 *   これにより DAOImpl 内の sessionFactory.getCurrentSession() が
 *   このトランザクションのSessionを返せるようになる。
 *   @Transactional がない状態で getCurrentSession() を呼ぶと例外になる。
 * ============================================================
 */
@Service
@Transactional  // クラスレベルに付けると全メソッドにトランザクションが適用される
public class UserServiceImpl implements UserService {

    /**
     * UserDao を DI で注入
     * 実際には UserDaoImpl のインスタンスが注入される（インターフェース経由）
     */
    @Autowired
    private UserDao userDao;

    /**
     * テストデータの初期化
     * ─────────────────────────────────────────────────────────
     * このメソッドが呼ばれると:
     *   1. トランザクション開始（@Transactionalにより）
     *   2. 複数の User を save()
     *   3. メソッド終了時に commit → INSERTがDBに反映される
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public void initTestData() {
        userDao.save(new User("山田 太郎", "yamada@example.com", 30, "開発部"));
        userDao.save(new User("鈴木 花子", "suzuki@example.com", 25, "営業部"));
        userDao.save(new User("田中 次郎", "tanaka@example.com", 35, "開発部"));
        userDao.save(new User("佐藤 美咲", "sato@example.com",   28, "人事部"));
        userDao.save(new User("高橋 健一", "takahashi@example.com", 42, "開発部"));
        userDao.save(new User("渡辺 由美", "watanabe@example.com", 31, "営業部"));
    }

    /** Entityとして全件取得 */
    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    /**
     * AliasToBeanResultTransformer を使って DTO として全件取得
     * DAOに処理を委譲するだけだが、@Transactionalの境界はここで管理される
     */
    @Override
    public List<UserDto> findAllAsDto() {
        return userDao.findAllAsDto();
    }

    /** 部署フィルタありで DTO 取得 */
    @Override
    public List<UserDto> findByDepartmentAsDto(String department) {
        return userDao.findByDepartmentAsDto(department);
    }

    /** Native SQLで DTO 取得 */
    @Override
    public List<UserDto> findAllAsDtoByNativeSql() {
        return userDao.findAllAsDtoByNativeSql();
    }

    /** Named Query（全件）で DTO 取得 */
    @Override
    public List<UserDto> findAllAsDtoByNamedQuery() {
        return userDao.findAllAsDtoByNamedQuery();
    }

    /** Named Query（部署フィルタ）で DTO 取得 */
    @Override
    public List<UserDto> findByDepartmentAsDtoByNamedQuery(String department) {
        return userDao.findByDepartmentAsDtoByNamedQuery(department);
    }

    /** 【検証①】余分カラムあり → 標準版 */
    @Override
    public List<UserDto> findAllWithExtraColumns_StandardTransformer() {
        return userDao.findAllWithExtraColumns_StandardTransformer();
    }

    /** 【検証②】余分カラムあり → Safe版 */
    @Override
    public List<UserDto> findAllWithExtraColumns_SafeTransformer() {
        return userDao.findAllWithExtraColumns_SafeTransformer();
    }

    /** 【検証③】余分カラムあり → KnownFields版（継承） */
    @Override
    public List<UserDto> findAllWithExtraColumns_KnownFieldsTransformer() {
        return userDao.findAllWithExtraColumns_KnownFieldsTransformer();
    }
}
