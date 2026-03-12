package com.example.resultmapping.dao;

import com.example.resultmapping.dto.UserDto;
import com.example.resultmapping.entity.User;

import java.util.List;

/**
 * ============================================================
 * UserDao インターフェース
 * ============================================================
 * このチュートリアルで示す ResultMapping パターン一覧:
 *
 *   ─ Native SQL + SqlResultSetMapping（マッピング名を直接指定）
 *     findAllAsDtoByNativeSql()
 *     findByDepartmentAsDtoByNativeSql()
 *
 *   ─ Named Native Query + SqlResultSetMapping（紐付け済み）
 *     findAllAsDtoByNamedNativeQuery()
 *     findByDepartmentAsDtoByNamedNativeQuery()
 *     findSummaryByNamedNativeQuery()         ← 部分カラムマッピング
 *     findAllEntityByNamedNativeQuery()       ← エンティティマッピング
 *
 *   ─ JPQL コンストラクタ式（SELECT NEW）
 *     findAllAsDtoByConstructorExpression()
 *     findByDepartmentAsDtoByConstructorExpression()
 *
 *   ─ Named JPQL Query（コンストラクタ式を Named Query 化）
 *     findAllAsDtoByNamedJpqlQuery()
 *     findByDepartmentAsDtoByNamedJpqlQuery()
 * ============================================================
 */
public interface UserDao {

    void save(User user);
    List<User> findAll();

    // ── Native SQL + SqlResultSetMapping ──────────────────────
    List<UserDto> findAllAsDtoByNativeSql();
    List<UserDto> findByDepartmentAsDtoByNativeSql(String department);

    // ── Named Native Query（マッピング紐付き）─────────────────
    List<UserDto> findAllAsDtoByNamedNativeQuery();
    List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department);
    List<UserDto> findSummaryByNamedNativeQuery();
    List<User>    findAllEntityByNamedNativeQuery();

    // ── JPQL コンストラクタ式 ─────────────────────────────────
    List<UserDto> findAllAsDtoByConstructorExpression();
    List<UserDto> findByDepartmentAsDtoByConstructorExpression(String department);

    // ── Named JPQL Query（コンストラクタ式）──────────────────
    List<UserDto> findAllAsDtoByNamedJpqlQuery();
    List<UserDto> findByDepartmentAsDtoByNamedJpqlQuery(String department);
}
