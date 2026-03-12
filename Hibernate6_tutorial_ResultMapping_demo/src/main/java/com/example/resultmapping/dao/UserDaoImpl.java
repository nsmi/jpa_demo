package com.example.resultmapping.dao;

import com.example.resultmapping.dto.UserDto;
import com.example.resultmapping.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================================
 * UserDaoImpl - DAO実装クラス（ResultMapping パターン）
 * ============================================================
 * このクラスのメイン学習ポイント:
 *
 *   Hibernate 4 の AliasToBeanResultTransformer に相当する処理を
 *   JPA 標準の ResultMapping 機能で実現する3つのアプローチ。
 *
 *   ┌────────────────────────────────────────────────────────┐
 *   │ アプローチ           │ SQL種別   │ マッピング定義場所  │
 *   ├────────────────────────────────────────────────────────┤
 *   │ SqlResultSetMapping  │ Native SQL│ orm.xml            │
 *   │ Named Native Query   │ Native SQL│ orm.xml（紐付き）  │
 *   │ コンストラクタ式     │ JPQL      │ コード or orm.xml  │
 *   └────────────────────────────────────────────────────────┘
 * ============================================================
 */
@Repository
public class UserDaoImpl implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void save(User user) {
        entityManager.persist(user);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAll() {
        return entityManager.createQuery("FROM User ORDER BY id", User.class).getResultList();
    }

    // =========================================================
    // ★★★ アプローチ① Native SQL + SqlResultSetMapping ★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント①】
     * createNativeQuery(sql, マッピング名) で SqlResultSetMapping を適用する
     * ─────────────────────────────────────────────────────────
     *
     * createNativeQuery(String sql, String resultSetMapping) の第2引数:
     *   orm.xml の <sql-result-set-mapping name="..."> の name 値を指定する。
     *   JPA はこのマッピング定義を参照して SELECT 結果を
     *   <constructor-result> に基づき UserDto コンストラクタで変換する。
     *
     * Hibernate 4 との対応:
     *   4: session.createSQLQuery(sql)
     *        .setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
     *   6: entityManager.createNativeQuery(sql, "UserDtoMapping")
     *
     * 大文字問題について:
     *   Hibernate 4 で addScalar() が必要だった理由（H2がカラム名を大文字化）は
     *   <constructor-result> では発生しない。
     *   <column name="id"> のマッチングは大文字小文字を区別しない実装が多く、
     *   Hibernate 6 では内部的に適切に処理されるため addScalar 不要。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNativeSql() {

        // createNativeQuery の第2引数に orm.xml で定義したマッピング名を指定
        return entityManager.createNativeQuery(
                "SELECT id, name, email, age, department FROM users ORDER BY id",
                "UserDtoMapping"   // ← orm.xml の <sql-result-set-mapping name="UserDtoMapping">
        ).getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント②】
     * Native SQL + setParameter + SqlResultSetMapping
     * ─────────────────────────────────────────────────────────
     * WHERE 句のパラメータは setParameter() でバインドする。
     * マッピング定義は orm.xml に委譲しているのでコードはシンプル。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNativeSql(String department) {

        return entityManager.createNativeQuery(
                "SELECT id, name, email, age, department "
                + "FROM users WHERE department = :department ORDER BY name",
                "UserDtoMapping"
        )
        .setParameter("department", department)
        .getResultList();
    }

    // =========================================================
    // ★★★ アプローチ② Named Native Query（マッピング紐付き）★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント③】
     * createNamedQuery() で Named Native Query を実行する
     * ─────────────────────────────────────────────────────────
     *
     * orm.xml の定義:
     *   <named-native-query name="User.findAllNative"
     *                       result-set-mapping="UserDtoMapping">
     *     <query>SELECT id, name, ... FROM users</query>
     *   </named-native-query>
     *
     * result-set-mapping が orm.xml 内で紐付き済みなので
     * Java コード側は名前を指定するだけでよい。
     * SQL 文字列もマッピング定義も一切コードに書かない最もすっきりした形。
     *
     * Hibernate 4 との対応:
     *   4: session.getNamedQuery("User.findAllAsDto")
     *   6: entityManager.createNamedQuery("User.findAllNative")
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNamedNativeQuery() {

        // orm.xml の <named-native-query name="User.findAllNative"> を実行
        // result-set-mapping="UserDtoMapping" が紐付いているため
        // getResultList() の戻り値は List<UserDto> になる
        return entityManager
                .createNamedQuery("User.findAllNative")
                .getResultList();
    }

    /**
     * Named Native Query + setParameter（部署フィルタ）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department) {

        return entityManager
                .createNamedQuery("User.findByDepartmentNative")
                .setParameter("department", department)
                .getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント④】
     * 部分カラムのみの Named Native Query（UserSummaryDtoMapping）
     * ─────────────────────────────────────────────────────────
     * orm.xml で UserSummaryDtoMapping（id, name, department の3カラム）を
     * 定義し、User.findSummaryNative クエリに紐付けた例。
     * 必要なカラムだけ SELECT することで通信コストを削減できる。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findSummaryByNamedNativeQuery() {

        // UserSummaryDtoMapping → UserDto(Long id, String name, String department)
        // の3引数コンストラクタが呼ばれる
        return entityManager
                .createNamedQuery("User.findSummaryNative")
                .getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント⑤】
     * エンティティマッピング（UserEntityMapping）
     * ─────────────────────────────────────────────────────────
     * <entity-result> を使った Named Native Query。
     * ネイティブSQL でも Hibernate 管理のエンティティとして取得できる。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAllEntityByNamedNativeQuery() {

        return entityManager
                .createNamedQuery("User.findAllEntityNative")
                .getResultList();
    }

    // =========================================================
    // ★★★ アプローチ③ JPQL コンストラクタ式（SELECT NEW）★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント⑥】
     * JPQL の SELECT NEW 構文でクエリ結果を DTO に直接マッピング
     * ─────────────────────────────────────────────────────────
     *
     * SELECT NEW 構文（コンストラクタ式）:
     *   JPQL の標準機能。ネイティブSQL も orm.xml のマッピング定義も不要。
     *   "SELECT NEW 完全修飾クラス名(引数...) FROM エンティティ名"
     *   → 各行に対してコンストラクタを呼び出して DTO を生成する
     *
     * メリット:
     *   ・ネイティブSQL 不要（JPQL なので DB 方言に依存しない）
     *   ・orm.xml のマッピング定義不要（コードだけで完結）
     *   ・createQuery の第2引数に UserDto.class を渡すと TypedQuery になる
     *     → キャストなしで List<UserDto> が取得できる
     *
     * デメリット:
     *   ・クラスの完全修飾名をクエリ文字列に直書きするためリファクタリング注意
     *   ・引数順序がコンストラクタと一致している必要がある
     *
     * Hibernate 4 との対応:
     *   4: query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
     *   6: entityManager.createQuery("SELECT NEW UserDto(...) FROM User u", UserDto.class)
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public List<UserDto> findAllAsDtoByConstructorExpression() {

        // SELECT NEW で直接 UserDto のコンストラクタを呼ぶ
        // 第2引数に UserDto.class を渡すと TypedQuery<UserDto> が返る
        return entityManager.createQuery(
                "SELECT NEW com.example.resultmapping.dto.UserDto("
                + "  u.id, u.name, u.email, u.age, u.department"
                + ") FROM User u ORDER BY u.id",
                UserDto.class
        ).getResultList();
    }

    /**
     * JPQL コンストラクタ式 + setParameter（部署フィルタ）
     */
    @Override
    public List<UserDto> findByDepartmentAsDtoByConstructorExpression(String department) {

        return entityManager.createQuery(
                "SELECT NEW com.example.resultmapping.dto.UserDto("
                + "  u.id, u.name, u.email, u.age, u.department"
                + ") FROM User u "
                + "WHERE u.department = :department "
                + "ORDER BY u.name",
                UserDto.class
        )
        .setParameter("department", department)
        .getResultList();
    }

    // =========================================================
    // ★★★ アプローチ④ Named JPQL Query（コンストラクタ式）★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント⑦】
     * orm.xml の Named JPQL Query（SELECT NEW）を実行する
     * ─────────────────────────────────────────────────────────
     *
     * orm.xml の定義:
     *   <named-query name="User.findAllDtoJpql">
     *     <query>
     *       SELECT NEW com.example.resultmapping.dto.UserDto(
     *           u.id, u.name, u.email, u.age, u.department
     *       ) FROM User u ORDER BY u.id
     *     </query>
     *   </named-query>
     *
     * createNamedQuery(name, UserDto.class) で TypedQuery<UserDto> が返る。
     * コンストラクタ式を orm.xml に外出しすることで
     * コードから JPQL を完全に排除できる。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public List<UserDto> findAllAsDtoByNamedJpqlQuery() {

        // orm.xml の <named-query name="User.findAllDtoJpql"> を実行
        // 第2引数に型を渡すと TypedQuery<UserDto> になる
        return entityManager
                .createNamedQuery("User.findAllDtoJpql", UserDto.class)
                .getResultList();
    }

    /**
     * Named JPQL Query + setParameter（部署フィルタ）
     */
    @Override
    public List<UserDto> findByDepartmentAsDtoByNamedJpqlQuery(String department) {

        return entityManager
                .createNamedQuery("User.findByDepartmentDtoJpql", UserDto.class)
                .setParameter("department", department)
                .getResultList();
    }
}
