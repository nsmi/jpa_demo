package com.example.resultmapping.dto;

/**
 * ============================================================
 * UserDto クラス（Data Transfer Object）
 * ============================================================
 * 役割:
 *   orm.xml の <sql-result-set-mapping> および
 *   JPQL コンストラクタ式（SELECT NEW）のマッピング先。
 *
 * ─────────────────────────────────────────────────────────────
 * コンストラクタの種類と用途
 * ─────────────────────────────────────────────────────────────
 *
 * ① 全カラムコンストラクタ（5引数）
 *    ・<constructor-result> で UserDtoMapping を使う場合
 *    ・JPQL の SELECT NEW で全フィールドを渡す場合
 *    ・<column> タグの順番とコンストラクタ引数の順番が一致している必要がある
 *
 * ② 部分カラムコンストラクタ（3引数）
 *    ・<constructor-result> で UserSummaryDtoMapping を使う場合
 *    ・SELECT するカラムを id, name, department の3つに絞った軽量マッピング
 *
 * ③ デフォルトコンストラクタ（引数なし）
 *    ・setTupleTransformer など他の方法との互換性のために定義
 *
 * ─────────────────────────────────────────────────────────────
 * Hibernate 4 の AliasToBeanResultTransformer との違い
 * ─────────────────────────────────────────────────────────────
 *   AliasToBeanResultTransformer: セッター（setXxx）を使ってフィールドを設定
 *     → デフォルトコンストラクタ + セッターが必要
 *   <constructor-result>:         コンストラクタを使ってインスタンスを生成
 *     → 引数付きコンストラクタが必要（セッターは不要）
 * ============================================================
 */
public class UserDto {

    private Long    id;
    private String  name;
    private String  email;
    private Integer age;
    private String  department;

    // -----------------------------------------------------------
    // ① 全カラムコンストラクタ（5引数）
    //    orm.xml の UserDtoMapping および JPQL SELECT NEW で使用
    //    引数の順番が <column> タグの順番と一致している必要がある
    // -----------------------------------------------------------
    public UserDto(Long id, String name, String email, Integer age, String department) {
        this.id         = id;
        this.name       = name;
        this.email      = email;
        this.age        = age;
        this.department = department;
    }

    // -----------------------------------------------------------
    // ② 部分カラムコンストラクタ（3引数）
    //    orm.xml の UserSummaryDtoMapping で使用（id, name, department のみ）
    // -----------------------------------------------------------
    public UserDto(Long id, String name, String department) {
        this.id         = id;
        this.name       = name;
        this.department = department;
    }

    // -----------------------------------------------------------
    // ③ デフォルトコンストラクタ
    // -----------------------------------------------------------
    public UserDto() {}

    // -----------------------------------------------------------
    // ゲッター / セッター
    // -----------------------------------------------------------
    public Long    getId()                          { return id; }
    public void    setId(Long id)                   { this.id = id; }
    public String  getName()                        { return name; }
    public void    setName(String name)             { this.name = name; }
    public String  getEmail()                       { return email; }
    public void    setEmail(String email)           { this.email = email; }
    public Integer getAge()                         { return age; }
    public void    setAge(Integer age)              { this.age = age; }
    public String  getDepartment()                  { return department; }
    public void    setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "UserDto{id=" + id + ", name='" + name + "', email='" + email
                + "', age=" + age + ", department='" + department + "'}";
    }
}
