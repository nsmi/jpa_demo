package com.example.hibernate6.dao;

import com.example.hibernate6.dto.UserDto;
import com.example.hibernate6.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.Query;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================================
 * UserDaoImpl - DAO実装クラス（Hibernate 6 版）
 * ============================================================
 * 役割:
 *   EntityManager を使って DB 操作を行う。
 *   Hibernate 4 版の Session に相当するのが JPA の EntityManager。
 *
 * ─────────────────────────────────────────────────────────────
 * Hibernate 4 → 6 の主要 API 変更まとめ
 * ─────────────────────────────────────────────────────────────
 *   取得方法:
 *     4: @Autowired SessionFactory → sessionFactory.getCurrentSession()
 *     6: @PersistenceContext EntityManager → entityManager（直接使用）
 *
 *   クエリ作成:
 *     4: session.createQuery(hql)      → 6: entityManager.createQuery(jpql)
 *     4: session.createSQLQuery(sql)   → 6: entityManager.createNativeQuery(sql)
 *     4: session.getNamedQuery(name)   → 6: entityManager.createNamedQuery(name)
 *
 *   結果変換:
 *     4: query.setResultTransformer(new AliasToBeanResultTransformer(Dto.class))
 *     6: query.unwrap(Query.class).setTupleTransformer((tuple, aliases) -> { ... })
 *
 *   型:
 *     4: org.hibernate.Query
 *     6: jakarta.persistence.TypedQuery / org.hibernate.query.Query（Hibernate拡張）
 * ─────────────────────────────────────────────────────────────
 *
 * @Repository:
 *   Hibernate 4 版と同様。DAOクラスを Spring Bean として登録し、
 *   JPA例外を Spring の DataAccessException に変換する。
 * ============================================================
 */
@Repository
public class UserDaoImpl implements UserDao {

    /**
     * EntityManager の注入
     * ─────────────────────────────────────────────────────────
     * @PersistenceContext:
     *   JPA 標準のアノテーション。Spring が管理する EntityManager を注入する。
     *   Hibernate 4 の @Autowired SessionFactory に相当する。
     *
     *   EntityManager はスレッドセーフではないが、
     *   Spring が @PersistenceContext で「スレッドセーフなプロキシ」を注入するため
     *   シングルトン Bean でも安全に使用できる。
     *   実際のEntityManagerは @Transactional のスコープ内で生成・管理される。
     * ─────────────────────────────────────────────────────────
     */
    @PersistenceContext
    private EntityManager entityManager;

    // =========================================================
    // 基本的な CRUD 操作（参考）
    // =========================================================

    /**
     * ユーザーを新規保存する
     * entityManager.persist() が Session.save() に相当。
     * INSERT SQL を発行し、生成された ID をエンティティにセットする。
     */
    @Override
    public void save(User user) {
        entityManager.persist(user);
    }

    /**
     * ID でユーザーを1件取得する
     * entityManager.find() が Session.get() に相当。
     * 即時に SELECT を発行し、見つからない場合は null を返す。
     */
    @Override
    public User findById(Long id) {
        return entityManager.find(User.class, id);
    }

    /**
     * 全ユーザーを Entity リストで取得する（通常の JPQL）
     * JPQL（Java Persistence Query Language）は
     * Hibernate の HQL をベースにした JPA 標準のクエリ言語。
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAll() {
        // createQuery の第2引数に戻り値の型クラスを渡すと TypedQuery が返る
        return entityManager
                .createQuery("FROM User ORDER BY id", User.class)
                .getResultList();
    }

    // =========================================================
    // ★★★ setTupleTransformer を使ったパターン ★★★
    // （Hibernate 4 の AliasToBeanResultTransformer に相当）
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント①】
     * JPQL + setTupleTransformer でクエリ結果を DTO にマッピングする
     * ─────────────────────────────────────────────────────────
     *
     * Hibernate 4 との対応:
     *   4: query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
     *   6: query.unwrap(Query.class).setTupleTransformer((tuple, aliases) -> { ... })
     *
     * setTupleTransformer(TupleTransformer<T> transformer) の仕組み:
     *   TupleTransformer は関数型インターフェース:
     *     T transformTuple(Object[] tuple, String[] aliases)
     *       tuple   : 1行分の値の配列（SELECT の各カラム値が順番に入る）
     *       aliases : 各値に対応するエイリアス名の配列（AS句で指定した名前）
     *     戻り値 T  : 変換後のオブジェクト（ここでは UserDto）
     *
     *   Hibernate 4 との大きな違い:
     *     Hibernate 4 の AliasToBeanResultTransformer は
     *     リフレクションで自動的にセッターを呼び出した。
     *     Hibernate 6 の setTupleTransformer はラムダ（またはメソッド参照）で
     *     開発者が明示的にマッピングを記述する。
     *     → 型安全で、IDE のリファクタリングサポートも受けやすい。
     *
     * unwrap(Query.class) について:
     *   entityManager.createQuery() は JPA 標準の TypedQuery を返す。
     *   setTupleTransformer() は Hibernate 独自拡張のため
     *   JPA 標準の TypedQuery には存在しない。
     *   unwrap() で Hibernate の org.hibernate.query.Query に変換することで
     *   Hibernate 固有 API にアクセスできる。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDto() {

        String jpql = "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department "
                + "FROM User u "
                + "ORDER BY u.id";

        // ─── ① JPA の createQuery で TypedQuery を生成 ─────────────────────
        // ─── ② unwrap() で Hibernate の Query インターフェースに変換 ──────────
        Query<UserDto> query = entityManager
                .createQuery(jpql)
                .unwrap(Query.class);

        // ─── ③ setTupleTransformer でラムダによるDTOマッピングを定義 ─────────
        // tuple  : Object[] - 1行分の値（SELECT した順番で格納）
        // aliases: String[] - 各値のエイリアス名（AS句で指定した名前）
        query.setTupleTransformer((tuple, aliases) -> {
            UserDto dto = new UserDto();
            for (int i = 0; i < aliases.length; i++) {
                // エイリアス名と一致するフィールドに値をセット
                switch (aliases[i]) {
                    case "id":         dto.setId(((Number) tuple[i]).longValue()); break;
                    case "name":       dto.setName((String)  tuple[i]);            break;
                    case "email":      dto.setEmail((String) tuple[i]);            break;
                    case "age":        dto.setAge((Integer)  tuple[i]);            break;
                    case "department": dto.setDepartment((String) tuple[i]);       break;
                }
            }
            return dto;
        });

        // ─── ④ クエリ実行（getResultList() は list() に相当） ───────────────
        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント②】
     * JPQL + setParameter + setTupleTransformer（部署フィルタ）
     * ─────────────────────────────────────────────────────────
     * Hibernate 4 版と同様に :parameter 形式でパラメータをバインドする。
     * setParameter() の使い方は Hibernate 4 から変わっていない。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDto(String department) {

        String jpql = "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department "
                + "FROM User u "
                + "WHERE u.department = :department "
                + "ORDER BY u.name";

        Query<UserDto> query = entityManager
                .createQuery(jpql)
                .unwrap(Query.class);

        // 名前付きパラメータ :department に値をバインド
        query.setParameter("department", department);

        query.setTupleTransformer((tuple, aliases) -> {
            UserDto dto = new UserDto();
            for (int i = 0; i < aliases.length; i++) {
                switch (aliases[i]) {
                    case "id":         dto.setId(((Number) tuple[i]).longValue()); break;
                    case "name":       dto.setName((String)  tuple[i]);            break;
                    case "email":      dto.setEmail((String) tuple[i]);            break;
                    case "age":        dto.setAge((Integer)  tuple[i]);            break;
                    case "department": dto.setDepartment((String) tuple[i]);       break;
                }
            }
            return dto;
        });

        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント③】
     * Native SQL + addScalar + setTupleTransformer
     * ─────────────────────────────────────────────────────────
     * Hibernate 4 版と同様、ネイティブSQLでは
     * H2 がカラム名を大文字に変換して返す問題がある。
     * Hibernate 6 でも addScalar() で対処する方法は同じ。
     *
     * 変更点:
     *   4: getSession().createSQLQuery(sql)       → SQLQuery
     *   6: entityManager.createNativeQuery(sql)   → jakarta.persistence.Query
     *      .unwrap(NativeQuery.class)             → org.hibernate.query.NativeQuery
     *
     *   addScalar の型指定:
     *   4: LongType.INSTANCE, StringType.INSTANCE など（org.hibernate.type）
     *   6: StandardBasicTypes.LONG, StandardBasicTypes.STRING など（変更）
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNativeSql() {

        // createNativeQuery() が createSQLQuery() に相当
        NativeQuery<UserDto> nativeQuery = entityManager
                .createNativeQuery(
                    "SELECT id, name, email, age, department FROM users ORDER BY id"
                )
                .unwrap(NativeQuery.class);

        // addScalar でエイリアス名と型を Hibernate 側で明示定義（大文字変換回避）
        // StandardBasicTypes.LONG が Hibernate 4 の LongType.INSTANCE に相当
        nativeQuery.addScalar("id",         StandardBasicTypes.LONG);
        nativeQuery.addScalar("name",       StandardBasicTypes.STRING);
        nativeQuery.addScalar("email",      StandardBasicTypes.STRING);
        nativeQuery.addScalar("age",        StandardBasicTypes.INTEGER);
        nativeQuery.addScalar("department", StandardBasicTypes.STRING);

        // setTupleTransformer で DTO にマッピング（JPQL の場合と同じ）
        nativeQuery.setTupleTransformer((tuple, aliases) -> {
            UserDto dto = new UserDto();
            for (int i = 0; i < aliases.length; i++) {
                switch (aliases[i]) {
                    case "id":         dto.setId(((Number) tuple[i]).longValue()); break;
                    case "name":       dto.setName((String)  tuple[i]);            break;
                    case "email":      dto.setEmail((String) tuple[i]);            break;
                    case "age":        dto.setAge((Integer)  tuple[i]);            break;
                    case "department": dto.setDepartment((String) tuple[i]);       break;
                }
            }
            return dto;
        });

        return nativeQuery.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント④】
     * createNamedQuery() + setTupleTransformer
     * （Hibernate 4 の getNamedQuery() に相当）
     * ─────────────────────────────────────────────────────────
     *
     * Hibernate 4 との対応:
     *   4: session.getNamedQuery("User.findAllAsDto")
     *   6: entityManager.createNamedQuery("User.findAllAsDto")
     *
     * Named Query の定義場所:
     *   Hibernate 4: hbm.xml の <query name="...">
     *   Hibernate 6: orm.xml の <named-query name="...">
     *
     * createNamedQuery() の戻り値は TypedQuery（JPA標準）なので
     * setTupleTransformer を使うには unwrap() が必要な点は同様。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNamedQuery() {

        // orm.xml の <named-query name="User.findAllAsDto"> を取得
        // Hibernate 4 の session.getNamedQuery("User.findAllAsDto") に相当
        Query<UserDto> query = entityManager
                .createNamedQuery("User.findAllAsDto")
                .unwrap(Query.class);

        query.setTupleTransformer((tuple, aliases) -> {
            UserDto dto = new UserDto();
            for (int i = 0; i < aliases.length; i++) {
                switch (aliases[i]) {
                    case "id":         dto.setId(((Number) tuple[i]).longValue()); break;
                    case "name":       dto.setName((String)  tuple[i]);            break;
                    case "email":      dto.setEmail((String) tuple[i]);            break;
                    case "age":        dto.setAge((Integer)  tuple[i]);            break;
                    case "department": dto.setDepartment((String) tuple[i]);       break;
                }
            }
            return dto;
        });

        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント⑤】
     * createNamedQuery() + setParameter + setTupleTransformer
     * ─────────────────────────────────────────────────────────
     * orm.xml の Named Query にパラメータをバインドして実行する。
     * Hibernate 4 版と同じ setParameter("department", value) の書き方。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNamedQuery(String department) {

        // orm.xml の <named-query name="User.findByDepartmentAsDto"> を取得
        Query<UserDto> query = entityManager
                .createNamedQuery("User.findByDepartmentAsDto")
                .unwrap(Query.class);

        // Named Query 内の :department に値をバインド
        query.setParameter("department", department);

        query.setTupleTransformer((tuple, aliases) -> {
            UserDto dto = new UserDto();
            for (int i = 0; i < aliases.length; i++) {
                switch (aliases[i]) {
                    case "id":         dto.setId(((Number) tuple[i]).longValue()); break;
                    case "name":       dto.setName((String)  tuple[i]);            break;
                    case "email":      dto.setEmail((String) tuple[i]);            break;
                    case "age":        dto.setAge((Integer)  tuple[i]);            break;
                    case "department": dto.setDepartment((String) tuple[i]);       break;
                }
            }
            return dto;
        });

        return query.getResultList();
    }
}
