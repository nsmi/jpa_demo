package com.example.hibernate6.dto;

/**
 * ============================================================
 * UserDto クラス（Data Transfer Object）
 * ============================================================
 * 役割:
 *   Hibernate 6 の setTupleTransformer() によるクエリ結果のマッピング先。
 *   Hibernate 4 版の AliasToBeanResultTransformer と同等の役割。
 *
 * ─────────────────────────────────────────────────────────────
 * Hibernate 4 → Hibernate 6 の API 変更点（重要）
 * ─────────────────────────────────────────────────────────────
 *   Hibernate 4:
 *     query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
 *     → AliasToBeanResultTransformer が内部でリフレクションを使い
 *       エイリアス名に対応するセッターを呼び出す
 *
 *   Hibernate 6:
 *     AliasToBeanResultTransformer は削除された
 *     setResultTransformer() も削除された
 *     代替: setTupleTransformer(TupleTransformer<T> transformer)
 *       TupleTransformer は関数型インターフェース:
 *         T transformTuple(Object[] tuple, String[] aliases)
 *       → 各行の値配列（tuple）とエイリアス名配列（aliases）を受け取り
 *         T 型のオブジェクトを返すラムダ式で実装する
 *
 * ─────────────────────────────────────────────────────────────
 * デフォルトコンストラクタの必要性:
 * ─────────────────────────────────────────────────────────────
 *   setTupleTransformer のラムダ内で new UserDto() として
 *   明示的にインスタンスを生成するため、
 *   Hibernate 4 ほど必須ではないが、習慣として定義しておく。
 * ============================================================
 */
public class UserDto {

    private Long    id;
    private String  name;
    private String  email;
    private Integer age;
    private String  department;

    /** デフォルトコンストラクタ */
    public UserDto() {}

    // -----------------------------------------------------------
    // ゲッター / セッター
    // setTupleTransformer のラムダ内から直接呼び出される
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
        return "UserDto{id=" + id
                + ", name='" + name + "'"
                + ", email='" + email + "'"
                + ", age=" + age
                + ", department='" + department + "'"
                + "}";
    }
}
