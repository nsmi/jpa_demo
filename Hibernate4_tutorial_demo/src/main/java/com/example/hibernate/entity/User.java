package com.example.hibernate.entity;

import java.io.Serializable;

/**
 * ============================================================
 * User エンティティクラス
 * ============================================================
 * 役割:
 *   DBの "users" テーブルに対応するPOJO（Plain Old Java Object）。
 *   HibernateがこのクラスのインスタンスとDBレコードを相互変換する。
 *
 * hbm.xml マッピング方式について:
 *   このクラスには @Entity などのアノテーションは一切ない。
 *   マッピング情報は User.hbm.xml に外出しされている。
 *   この「XMLマッピング方式」はHibernate3〜4の時代に主流だった。
 *
 * Serializable について:
 *   Hibernateの2次キャッシュや分散環境では
 *   エンティティのシリアライズが必要になるため実装が推奨される。
 * ============================================================
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // -----------------------------------------------------------
    // フィールド（DBカラムとマッピングされる）
    // hbm.xml で定義した name属性と一致させる必要がある
    // -----------------------------------------------------------

    /** 主キー（AUTO_INCREMENT） */
    private Long id;

    /** ユーザー名（NOT NULL） */
    private String name;

    /** メールアドレス */
    private String email;

    /** 年齢 */
    private Integer age;

    /** 所属部署 */
    private String department;

    // -----------------------------------------------------------
    // コンストラクタ
    // Hibernateはデフォルトコンストラクタ（引数なし）を使って
    // インスタンスを生成するため、必ず定義が必要
    // -----------------------------------------------------------

    /** Hibernateが使用するデフォルトコンストラクタ（必須） */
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
    // Hibernateはリフレクションでこれらを呼び出してフィールドにアクセスする
    // -----------------------------------------------------------

    public Long getId()                    { return id; }
    public void setId(Long id)             { this.id = id; }

    public String getName()                { return name; }
    public void setName(String name)       { this.name = name; }

    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }

    public Integer getAge()                { return age; }
    public void setAge(Integer age)        { this.age = age; }

    public String getDepartment()             { return department; }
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
