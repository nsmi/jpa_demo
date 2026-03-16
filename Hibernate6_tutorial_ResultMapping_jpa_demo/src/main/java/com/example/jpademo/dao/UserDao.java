package com.example.jpademo.dao;

import java.util.List;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

/**
 * UserDao インターフェース。
 * 純粋な JPA 標準 API（jakarta.persistence.*）のみを使って実装する。
 */
public interface UserDao {

    void save(User user);

    // ── em.createQuery(jpql, Class) ───────────────────────────
    List<User>    findAllEntity();
    List<UserDto> findAllAsDtoByConstructorExpr();
    List<UserDto> findByDepartmentAsDtoByConstructorExpr(String department);

    // ── em.createNativeQuery(sql, mappingName) ────────────────
    List<UserDto> findAllAsDtoByNativeSql();
    List<UserDto> findByDepartmentAsDtoByNativeSql(String department);
    List<UserDto> findSummaryAsDtoByNativeSql();
    List<User>    findAllEntityByNativeSql();

    // ── em.createNamedQuery(name, Class) ─────────────────────
    List<UserDto> findAllAsDtoByNamedQuery();
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);

    // ── em.createNamedQuery(name)（Named Native Query）────────
    List<UserDto> findAllAsDtoByNamedNativeQuery();
    List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department);
    List<UserDto> findSummaryAsDtoByNamedNativeQuery();
    List<User>    findAllEntityByNamedNativeQuery();

    // ── SQLカラム数 ＞ DTOフィールド数 の検証 ─────────────────
    /** 【検証①】余分カラムあり + createNativeQuery(sql, "UserDtoMapping")
     *           → <constructor-result> が自動フィルタ → 例外なし */
    List<UserDto> findAllWithExtraColumns_NativeSqlMapping();

    /** 【検証②-A】余分カラムあり + createNativeQuery(sql, User.class)
     *             → 余分カラムは無視される → 例外なし */
    List<User> findAllWithExtraColumns_EntityClass();

    /** 【検証②-B】主キー欠落 + createNativeQuery(sql, User.class)
     *             → 主キーが取得できないためエラー発生（こちらが本当のエラーケース） */
    List<User> findAllWithMissingPrimaryKey();

    /** 【検証③】余分カラムあり + Named Native Query（result-set-mapping 紐付き）
     *           → マッピング定義がフィルタとして機能 → 例外なし */
    List<UserDto> findAllWithExtraColumns_NamedNativeQuery();

    /** 【検証④】AS で全カラムを明示 + email カラムを意図的に欠落させた Named Native Query
     *           → <constructor-result> に <column name="email"> が定義されているため
     *              ResultSet に email が存在しないとエラーになることを確認 */
    List<User> findAllWithMissingEmailColumn_NamedNativeQuery();
}
