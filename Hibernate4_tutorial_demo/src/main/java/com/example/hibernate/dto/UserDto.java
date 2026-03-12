package com.example.hibernate.dto;

/**
 * ============================================================
 * UserDto クラス（Data Transfer Object）
 * ============================================================
 * 役割:
 *   AliasToBeanResultTransformer によるクエリ結果のマッピング先。
 *   HQLまたはNative SQLで "AS カラム名" で指定したエイリアスと
 *   このクラスのフィールド名（またはセッター名）を一致させることで
 *   自動的にオブジェクトへ変換される。
 *
 * ─────────────────────────────────────────────────────────────
 * AliasToBeanResultTransformer の動作原理:
 * ─────────────────────────────────────────────────────────────
 *   1. Hibernateがクエリ結果の各行をObject[]として取得
 *   2. Object[]の各要素のエイリアス名を取得
 *      例: "SELECT u.name AS name, u.age AS age FROM User u"
 *           → エイリアス = ["name", "age"]
 *   3. エイリアス名に対応するセッターを呼び出す
 *      "name" → setName(value) を呼び出す
 *      "age"  → setAge(value)  を呼び出す
 *   4. すべてのエイリアスを処理してDTOオブジェクトを返す
 *
 * ─────────────────────────────────────────────────────────────
 * 注意点:
 * ─────────────────────────────────────────────────────────────
 *   - デフォルトコンストラクタ（引数なし）が必須
 *   - エイリアス名とセッター名は大文字小文字を区別する
 *     例: AS "Name" → setName() ではなく setN ame() を探すので注意
 *   - Entityクラスをそのまま使うのではなく、
 *     必要なカラムだけを持つDTOを作ることでパフォーマンス向上
 *
 * ─────────────────────────────────────────────────────────────
 * Entity vs DTO の使い分け:
 * ─────────────────────────────────────────────────────────────
 *   Entity: DBの1テーブル全体を表す。Hibernateの管理下（永続化コンテキスト）
 *   DTO:    特定のクエリ用の軽量オブジェクト。Hibernateの管理外（ただのPOJO）
 *           → 画面表示用・API応答用など、必要なデータだけを運ぶ「入れ物」
 * ============================================================
 */
public class UserDto {

    // -----------------------------------------------------------
    // フィールド
    // HQLのエイリアス名と対応させる
    // 例: SELECT u.name AS name → このフィールド name に値が入る
    // -----------------------------------------------------------

    /** ユーザーID */
    private Long id;

    /** ユーザー名 */
    private String name;

    /** メールアドレス */
    private String email;

    /** 年齢 */
    private Integer age;

    /** 所属部署 */
    private String department;

    // -----------------------------------------------------------
    // デフォルトコンストラクタ（AliasToBeanResultTransformer が必要とする）
    // リフレクションでインスタンスを生成するため必須
    // -----------------------------------------------------------
    public UserDto() {}

    // -----------------------------------------------------------
    // ゲッター / セッター
    // AliasToBeanResultTransformer はセッターを呼び出してフィールドに値を注入する
    // -----------------------------------------------------------

    public Long getId()                    { return id; }
    public void setId(Long id)             { this.id = id; }

    public String getName()                { return name; }
    public void setName(String name)       { this.name = name; }

    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }

    public Integer getAge()                { return age; }
    public void setAge(Integer age)        { this.age = age; }

    public String getDepartment()                    { return department; }
    public void setDepartment(String department)     { this.department = department; }

    @Override
    public String toString() {
        return "UserDto{id=" + id
                + ", name='" + name + "'"
                + ", email='" + email + "'"
                + ", age=" + age
                + ", department='" + department + "'"
                + "}";
    }
}
