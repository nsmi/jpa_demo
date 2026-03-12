package com.example.hibernate6.entity;

import jakarta.persistence.Entity;
import java.io.Serializable;

/**
 * ============================================================
 * User エンティティクラス
 * ============================================================
 * 役割:
 *   DB の "users" テーブルに対応する JPA エンティティ。
 *
 * Hibernate 4 版との違い（マッピング方式）:
 *   Hibernate 4: アノテーションなし、hbm.xml にすべて定義
 *   Hibernate 6: @Entity のみ必須、その他の定義は orm.xml に外出し
 *
 * @Entity アノテーション（jakarta.persistence.Entity）:
 *   このクラスが JPA エンティティであることを宣言する唯一の必須アノテーション。
 *   テーブル名・カラム名・主キーの定義は orm.xml に委譲しているため
 *   @Table / @Column / @Id などのアノテーションはここには不要。
 *
 * jakarta.persistence vs javax.persistence:
 *   Spring Boot 3 / Jakarta EE 10 からパッケージが
 *   javax.persistence.* → jakarta.persistence.* に変更された。
 *   Spring Boot 2 以前のコードをそのまま使うとコンパイルエラーになるので注意。
 * ============================================================
 */
@Entity  // JPA エンティティとして登録する唯一の必須アノテーション
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // -----------------------------------------------------------
    // フィールド
    // テーブル名・カラム名・制約は orm.xml で定義している
    // -----------------------------------------------------------

    /** 主キー（orm.xml で IDENTITY 生成を定義） */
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
    // コンストラクタ
    // JPA はデフォルトコンストラクタ（引数なし）を使ってインスタンス生成する
    // -----------------------------------------------------------

    /** JPA が使用するデフォルトコンストラクタ（必須） */
    public User() {}

    /** 初期データ作成用のコンストラクタ */
    public User(String name, String email, Integer age, String department) {
        this.name       = name;
        this.email      = email;
        this.age        = age;
        this.department = department;
    }

    // -----------------------------------------------------------
    // ゲッター / セッター
    // -----------------------------------------------------------

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public String getName()                      { return name; }
    public void setName(String name)             { this.name = name; }

    public String getEmail()                     { return email; }
    public void setEmail(String email)           { this.email = email; }

    public Integer getAge()                      { return age; }
    public void setAge(Integer age)              { this.age = age; }

    public String getDepartment()                { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "User{id=" + id
                + ", name='" + name + "'"
                + ", email='" + email + "'"
                + ", age=" + age
                + ", department='" + department + "'"
                + "}";
    }
}
