package com.example.jpademo.service;

import java.util.List;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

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

    // ── SQLカラム数 ＞ DTOフィールド数 の検証 ─────────────────
    /** 【検証①】余分カラムあり + createNativeQuery(sql, mappingName) → 自動無視 */
    List<UserDto> findAllWithExtraColumns_NativeSqlMapping();
    /** 【検証②-A】余分カラムあり + createNativeQuery(sql, Entity.class) → 余分カラムは無視される */
    List<User>    findAllWithExtraColumns_EntityClass();
    /** 【検証②-B】主キー欠落 + createNativeQuery(sql, Entity.class) → エラー発生 */
    List<User>    findAllWithMissingPrimaryKey();
    /** 【検証③】余分カラムあり + Named Native Query → マッピング定義が自動フィルタ */
    List<UserDto> findAllWithExtraColumns_NamedNativeQuery();

    /** 【検証④】AS で全カラム明示 + email を意図的に欠落 → エラー発生を確認 */
    List<User> findAllWithMissingEmailColumn_NamedNativeQuery();
}
