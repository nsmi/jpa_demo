package com.example.hibernate.dao;

import com.example.hibernate.dto.UserDto;
import com.example.hibernate.entity.User;

import java.util.List;

/**
 * ============================================================
 * UserDao インターフェース
 * ============================================================
 * 役割:
 *   ユーザーデータへのアクセスメソッドを定義するDAOインターフェース。
 *
 * DAOパターン（Data Access Object）について:
 *   - DBアクセスロジックをビジネスロジックから分離する設計パターン
 *   - インターフェースと実装を分離することで:
 *     1. テスト時にモック実装に差し替え可能
 *     2. DB技術（Hibernate→JPA等）を変えても呼び出し側を変更不要
 *     3. @Transactionalの境界を明確化
 *
 * このインターフェースを実装する UserDaoImpl が実際の
 * Hibernate操作（Session, Query）を担当する。
 * ============================================================
 */
public interface UserDao {

    /**
     * ユーザーを新規保存する
     * @param user 保存するユーザーエンティティ
     */
    void save(User user);

    /**
     * IDでユーザーを1件取得する（Entityとして取得）
     * @param id ユーザーID
     * @return Userエンティティ（見つからない場合はnull）
     */
    User findById(Long id);

    /**
     * 全ユーザーをEntityリストで取得する（通常のHQL）
     * @return Userエンティティのリスト
     */
    List<User> findAll();

    /**
     * ─────────────────────────────────────────────────────────
     * AliasToBeanResultTransformer を使って全ユーザーをDTOで取得する
     * ─────────────────────────────────────────────────────────
     * 特徴:
     *   HQLの各カラムに付けた "AS エイリアス名" が
     *   UserDto のフィールド名（セッター名）と一致することで
     *   自動的に UserDto にマッピングされる。
     *
     * @return UserDtoのリスト
     */
    List<UserDto> findAllAsDto();

    /**
     * ─────────────────────────────────────────────────────────
     * 部署を指定してDTOリストを取得する（HQL + ResultTransformer）
     * ─────────────────────────────────────────────────────────
     * @param department 部署名
     * @return 該当部署のUserDtoリスト
     */
    List<UserDto> findByDepartmentAsDto(String department);

    /**
     * ─────────────────────────────────────────────────────────
     * Native SQLでAliasToBeanResultTransformerを使う例
     * ─────────────────────────────────────────────────────────
     * HQLだけでなくSQLでも同じResultTransformerが使える。
     * @return UserDtoのリスト
     */
    List<UserDto> findAllAsDtoByNativeSql();

    /**
     * ─────────────────────────────────────────────────────────
     * getNamedQuery() で Named Query を呼び出す例（全件取得）
     * ─────────────────────────────────────────────────────────
     * Named Query は User.hbm.xml の <query name="..."> で定義済み。
     * session.getNamedQuery("User.findAllAsDto") で取得して
     * setResultTransformer を適用する。
     *
     * @return UserDtoのリスト
     */
    List<UserDto> findAllAsDtoByNamedQuery();

    /**
     * ─────────────────────────────────────────────────────────
     * getNamedQuery() + setParameter の例（部署フィルタ）
     * ─────────────────────────────────────────────────────────
     * Named Query 内に定義した :department パラメータを
     * setParameter() でバインドして実行する。
     *
     * @param department 部署名
     * @return 該当部署のUserDtoリスト
     */
    List<UserDto> findByDepartmentAsDtoByNamedQuery(String department);

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証①】SQLカラム数 ＞ DTOフィールド数 → 標準版（例外発生）
     * ─────────────────────────────────────────────────────────
     * 余分カラム（salary, createdAt）を含むSQLを
     * 標準の AliasToBeanResultTransformer で実行する。
     * → PropertyNotFoundException が発生することを確認する。
     */
    List<UserDto> findAllWithExtraColumns_StandardTransformer();

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証②】SQLカラム数 ＞ DTOフィールド数 → Safe版（スキップ）
     * ─────────────────────────────────────────────────────────
     * 同じSQLを SafeAliasToBeanResultTransformer で実行する。
     * → 余分カラムはスキップされ、正常に List<UserDto> が返る。
     */
    List<UserDto> findAllWithExtraColumns_SafeTransformer();

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証③】SQLカラム数 ＞ DTOフィールド数 → KnownFields版（継承）
     * ─────────────────────────────────────────────────────────
     * AliasToBeanResultTransformer を継承した
     * AliasToKnownFieldsBeanResultTransformer を使用する。
     * transformTuple() でDTOフィールドに存在するエイリアスだけ
     * フィルタしてから super に委譲する。
     */
    List<UserDto> findAllWithExtraColumns_KnownFieldsTransformer();
}
