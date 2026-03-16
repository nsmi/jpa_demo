package com.example.hibernate.service;

import com.example.hibernate.dto.UserDto;
import com.example.hibernate.entity.User;

import java.util.List;

/**
 * ============================================================
 * UserService インターフェース
 * ============================================================
 * 役割:
 *   ビジネスロジック層のインターフェース。
 *   DAOを呼び出してデータを取得・加工し、呼び出し元に返す。
 *
 * Service層の責務:
 *   - トランザクション境界の管理（@Transactional）
 *   - 複数DAOをまたいだ処理の調整
 *   - ビジネスルールの適用
 * ============================================================
 */
public interface UserService {

    /** テストデータを初期化して保存する */
    void initTestData();

    /** 全ユーザーをEntityで取得 */
    List<User> findAll();

    /** 全ユーザーをDTOで取得（AliasToBeanResultTransformer使用） */
    List<UserDto> findAllAsDto();

    /** 部署でフィルタしてDTOで取得 */
    List<UserDto> findByDepartmentAsDto(String department);

    /** Native SQLでDTOを取得 */
    List<UserDto> findAllAsDtoByNativeSql();

    /** Named Query（全件）でDTOを取得 */
    List<UserDto> findAllAsDtoByNamedQuery();

    /** Named Query（部署フィルタ）でDTOを取得 */
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);

    /** 【検証①】余分カラムあり → 標準版 → PropertyNotFoundException */
    List<UserDto> findAllWithExtraColumns_StandardTransformer();

    /** 【検証②】余分カラムあり → Safe版 → 正常にスキップ */
    List<UserDto> findAllWithExtraColumns_SafeTransformer();

    /** 【検証③】余分カラムあり → KnownFields版（継承）→ DTOフィールドのみマッピング */
    List<UserDto> findAllWithExtraColumns_KnownFieldsTransformer();
}
