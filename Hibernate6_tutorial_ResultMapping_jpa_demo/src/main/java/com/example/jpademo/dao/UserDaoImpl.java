package com.example.jpademo.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

/**
 * ============================================================
 * UserDaoImpl - JPA 標準 API 実装クラス（このチュートリアルのメイン）
 * ============================================================
 * 方針:
 *   jakarta.persistence.* パッケージのクラスのみを使用する。
 *   Hibernate 固有クラス（org.hibernate.*）は一切 import しない。
 *
 * ─────────────────────────────────────────────────────────────
 * 使用する JPA 標準 API 一覧
 * ─────────────────────────────────────────────────────────────
 *   EntityManager em = ...;  // @PersistenceContext で注入
 *
 *   ① em.createQuery(jpql)
 *        → JPQL を文字列で渡してクエリを作成する（非型付き）
 *          戻り値: Query
 *
 *   ② em.createQuery(jpql, Class<T>)
 *        → 戻り値の型を指定して JPQL クエリを作成する（型付き）
 *          戻り値: TypedQuery<T>
 *          getResultList() で List<T> が直接返る（キャスト不要）
 *
 *   ③ em.createNativeQuery(sql)
 *        → ネイティブ SQL を実行する（非型付き）
 *          戻り値: Query
 *          getResultList() は List<Object[]> を返す
 *
 *   ④ em.createNativeQuery(sql, resultSetMappingName)
 *        → orm.xml の <sql-result-set-mapping> を適用して実行する
 *          戻り値: Query（型情報はマッピング定義に委ねる）
 *          getResultList() はマッピング定義に従ったオブジェクトのリストを返す
 *
 *   ⑤ em.createNamedQuery(name)
 *        → orm.xml の <named-query> / <named-native-query> を実行する（非型付き）
 *          戻り値: Query
 *
 *   ⑥ em.createNamedQuery(name, Class<T>)
 *        → 型付き Named Query を実行する
 *          戻り値: TypedQuery<T>
 *          JPQL の Named Query（SELECT NEW を含む）に対して使える
 *
 * ─────────────────────────────────────────────────────────────
 * Hibernate 拡張との比較
 * ─────────────────────────────────────────────────────────────
 *   Hibernate 拡張（前プロジェクト）:
 *     query.unwrap(org.hibernate.query.Query.class)
 *          .setTupleTransformer((tuple, aliases) -> { ... })
 *
 *   JPA 標準（このプロジェクト）:
 *     em.createNativeQuery(sql, "UserDtoMapping")   // マッピング名指定だけ
 *     em.createNamedQuery("UserDao.findAll", UserDto.class)  // 名前指定だけ
 *
 *   → JPA 標準の方がコードが大幅にシンプルになる
 *   → unwrap / setTupleTransformer / addScalar が不要
 * ============================================================
 */
@Repository
public class UserDaoImpl implements UserDao {

    /**
     * EntityManager の注入。
     * @PersistenceContext は JPA 標準アノテーション。
     * Spring がスレッドセーフなプロキシを注入する。
     */
    @PersistenceContext
    private EntityManager em;

    @Override
    public void save(User user) {
        em.persist(user);
    }

    // =========================================================
    // em.createQuery(jpql, Class<T>) — TypedQuery パターン
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン①】em.createQuery(jpql, Class<T>)
     * ─────────────────────────────────────────────────────────
     * 型付き JPQL クエリ。
     * 第2引数に戻り値の型クラスを渡すことで
     * TypedQuery<User> が返り、getResultList() で List<User> が得られる。
     * キャストや @SuppressWarnings("unchecked") が不要。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public List<User> findAllEntity() {

        // TypedQuery<User> — 型安全なクエリ
        TypedQuery<User> query = em.createQuery(
                "FROM User ORDER BY id",
                User.class  // ← 戻り値の型を指定
        );

        return query.getResultList();  // List<User> が直接返る
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン②】em.createQuery(jpql, Class<T>) + SELECT NEW
     * ─────────────────────────────────────────────────────────
     * JPQL のコンストラクタ式（SELECT NEW）と TypedQuery の組み合わせ。
     * orm.xml のマッピング定義も Hibernate 拡張も一切不要な
     * 最もシンプルな DTO マッピング方法。
     *
     * "SELECT NEW 完全修飾クラス名(引数...) FROM エンティティ名"
     *   → 各行の値を引数にして DTO のコンストラクタを呼び出す
     *   → 第2引数に UserDto.class を渡すと TypedQuery<UserDto> が返る
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public List<UserDto> findAllAsDtoByConstructorExpr() {

        TypedQuery<UserDto> query = em.createQuery(
                "SELECT NEW com.example.jpademo.dto.UserDto("
                + "  u.id, u.name, u.email, u.age, u.department"
                + ") FROM User u ORDER BY u.id",
                UserDto.class  // ← TypedQuery<UserDto> になる
        );

        return query.getResultList();  // List<UserDto>（キャスト不要）
    }

    /**
     * SELECT NEW + setParameter（部署フィルタ）
     */
    @Override
    public List<UserDto> findByDepartmentAsDtoByConstructorExpr(String department) {

        TypedQuery<UserDto> query = em.createQuery(
                "SELECT NEW com.example.jpademo.dto.UserDto("
                + "  u.id, u.name, u.email, u.age, u.department"
                + ") FROM User u "
                + "WHERE u.department = :department "
                + "ORDER BY u.name",
                UserDto.class
        );

        // setParameter はパラメータ名とバインド値を指定する
        // 型は自動推論されるため明示不要
        query.setParameter("department", department);

        return query.getResultList();
    }

    // =========================================================
    // em.createNativeQuery(sql, mappingName) — ResultSetMapping パターン
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン③】em.createNativeQuery(sql, resultSetMappingName)
     * ─────────────────────────────────────────────────────────
     * ネイティブ SQL の結果を orm.xml の <sql-result-set-mapping> で変換する。
     *
     * createNativeQuery(String sql, String resultSetMapping):
     *   第1引数: 実行するネイティブ SQL
     *   第2引数: orm.xml の <sql-result-set-mapping name="..."> の name 値
     *   戻り値 : Query（非型付き）
     *            getResultList() は <constructor-result> の定義に従い
     *            UserDto のコンストラクタを呼んだ結果のリストを返す
     *
     * Hibernate 4 との対応:
     *   4: session.createSQLQuery(sql)
     *        .addScalar("id", LongType.INSTANCE)
     *        .setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
     *   6(JPA): em.createNativeQuery(sql, "UserDtoMapping")
     *   → 3行 → 1行、addScalar も setResultTransformer も不要
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNativeSql() {

        // 第2引数に orm.xml の <sql-result-set-mapping name="UserDtoMapping"> を指定
        Query query = em.createNativeQuery(
                "SELECT id, name, email, age, department FROM users ORDER BY id",
                "UserDtoMapping"  // ← orm.xml のマッピング名
        );

        return query.getResultList();
    }

    /**
     * em.createNativeQuery + setParameter（部署フィルタ）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNativeSql(String department) {

        Query query = em.createNativeQuery(
                "SELECT id, name, email, age, department "
                + "FROM users WHERE department = :department ORDER BY name",
                "UserDtoMapping"
        );

        query.setParameter("department", department);

        return query.getResultList();
    }

    /**
     * 部分カラムのネイティブ SQL + UserSummaryDtoMapping
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findSummaryAsDtoByNativeSql() {

        // UserSummaryDtoMapping → UserDto(Long id, String name, String department) の3引数コンストラクタ
        Query query = em.createNativeQuery(
                "SELECT id, name, department FROM users ORDER BY department, name",
                "UserSummaryDtoMapping"
        );

        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン④】em.createNativeQuery(sql, Entity.class)
     * ─────────────────────────────────────────────────────────
     * 第2引数にエンティティクラスを渡すと
     * ネイティブ SQL の結果をエンティティとして受け取れる。
     * <sql-result-set-mapping> の <entity-result> と同等の効果。
     *
     * createNativeQuery(String sql, Class<T> resultClass):
     *   第2引数: エンティティクラス（@Entity が付いたクラス）
     *   戻り値 : Query（非型付き、実態は List<User>）
     *   ※ この場合、SELECT するカラム名はエンティティのカラム名と一致している必要がある
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAllEntityByNativeSql() {

        // 第2引数にエンティティクラスを渡す（マッピング名ではなくクラスオブジェクト）
        Query query = em.createNativeQuery(
                "SELECT id, name, email, age, department FROM users ORDER BY id",
                User.class  // ← エンティティクラスを指定
        );

        return query.getResultList();
    }

    // =========================================================
    // em.createNamedQuery(name, Class<T>) — Named JPQL Query パターン
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン⑤】em.createNamedQuery(name, Class<T>)
     * ─────────────────────────────────────────────────────────
     * orm.xml の <named-query>（JPQL）を名前で取得して実行する。
     *
     * createNamedQuery(String name, Class<T> resultClass):
     *   第1引数: orm.xml の <named-query name="..."> の name 値
     *   第2引数: 戻り値の型クラス
     *   戻り値 : TypedQuery<T> — 型安全
     *
     * orm.xml の Named Query には SELECT NEW が定義済みなので
     * Java コードは名前とパラメータを指定するだけでよい。
     * SQL/JPQL 文字列を Java コードに一切書かない最もすっきりした形。
     *
     * Hibernate 4 との対応:
     *   4: session.getNamedQuery("User.findAllAsDto")
     *        .setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))
     *   6(JPA): em.createNamedQuery("UserDao.findAll", UserDto.class)
     * ─────────────────────────────────────────────────────────
     */
    @Override
    public List<UserDto> findAllAsDtoByNamedQuery() {

        // orm.xml の <named-query name="UserDao.findAll"> を取得
        TypedQuery<UserDto> query = em.createNamedQuery(
                "UserDao.findAll",  // ← orm.xml の name 属性値
                UserDto.class       // ← TypedQuery<UserDto> になる
        );

        return query.getResultList();
    }

    /**
     * Named JPQL Query + setParameter（部署フィルタ）
     */
    @Override
    public List<UserDto> findByDepartmentAsDtoByNamedQuery(String department) {

        TypedQuery<UserDto> query = em.createNamedQuery(
                "UserDao.findByDepartment",
                UserDto.class
        );

        query.setParameter("department", department);

        return query.getResultList();
    }

    // =========================================================
    // em.createNamedQuery(name) — Named Native Query パターン
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【パターン⑥】em.createNamedQuery(name)（Named Native Query）
     * ─────────────────────────────────────────────────────────
     * orm.xml の <named-native-query>（ネイティブSQL）を名前で実行する。
     *
     * Named Native Query は result-set-mapping が orm.xml 内で紐付き済みのため
     * Java コードでマッピング名を指定する必要すらない。
     * クエリ名を渡すだけで DTO のリストが返る。
     *
     * createNamedQuery(String name):
     *   第2引数なし版。戻り値は Query（非型付き）。
     *   Named Native Query に対して型クラスを渡せない点に注意。
     *   （TypedQuery は JPQL Named Query にのみ使用可能）
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNamedNativeQuery() {

        // orm.xml の <named-native-query name="UserDao.findAllNative"
        //                               result-set-mapping="UserDtoMapping"> を実行
        Query query = em.createNamedQuery("UserDao.findAllNative");

        return query.getResultList();
    }

    /**
     * Named Native Query + setParameter（部署フィルタ）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNamedNativeQuery(String department) {

        Query query = em.createNamedQuery("UserDao.findByDepartmentNative");
        query.setParameter("department", department);

        return query.getResultList();
    }

    /**
     * Named Native Query（部分カラム: UserSummaryDtoMapping）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findSummaryAsDtoByNamedNativeQuery() {

        Query query = em.createNamedQuery("UserDao.findSummaryNative");

        return query.getResultList();
    }

    /**
     * Named Native Query（エンティティマッピング: UserEntityMapping）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAllEntityByNamedNativeQuery() {

        Query query = em.createNamedQuery("UserDao.findAllEntityNative");

        return query.getResultList();
    }

    // =========================================================
    // ★★★ SQLカラム数 ＞ DTOフィールド数 の検証 ★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証①】createNativeQuery(sql, "UserDtoMapping")
     *          余分カラムは <constructor-result> が自動的に無視する
     * ─────────────────────────────────────────────────────────
     * SQL に UserDto にない salary, created_at を追加しても
     * <constructor-result> は id/name/email/age/department の5カラムしか
     * 定義していないため、余分カラムは JPA レベルで完全に無視される。
     *
     * Hibernate 4 との比較:
     *   4: カスタム Transformer（SafeAlias / KnownFields）が必要だった
     *   6(JPA): <sql-result-set-mapping> がフィルタとして機能するため不要
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllWithExtraColumns_NativeSqlMapping() {

        // SQL に余分カラム（salary, created_at）を含む
        Query query = em.createNativeQuery(
                "SELECT id, name, email, age, department, "
                + "  0  AS salary, "       // ← UserDto にフィールドなし
                + "  id AS created_at "    // ← UserDto にフィールドなし
                + "FROM users ORDER BY id",
                "UserDtoMapping"           // ← 5カラムしか定義されていないマッピング
        );

        // <constructor-result> の定義通り5カラムのみコンストラクタに渡される
        // salary / created_at は JPA が自動的に無視する → 例外なし
        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証②-A】createNativeQuery(sql, User.class) + 余分カラムあり
     *            → 余分カラムは無視されてエラーにならない
     * ─────────────────────────────────────────────────────────
     * createNativeQuery(sql, User.class) の動作:
     *   Hibernate はエンティティの orm.xml マッピングを参照して
     *   結果セットから id/name/email/age/department を拾い上げる。
     *   salary のようにエンティティにないカラムは検索対象外なので
     *   余分カラムは静かに無視される → 例外なし。
     *
     * ※ 以前のコメントで「エラーになる」と記載していたが誤りであった。
     *    正しくは「余分カラムは無視される」。
     *
     * 期待結果: 例外なし、User エンティティのリストが正常に返る
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAllWithExtraColumns_EntityClass() {

        // salary を含む SQL でも User.class を指定すれば余分カラムは無視される
        Query query = em.createNativeQuery(
                "SELECT id, name, email, age, department, "
                + "  0  AS salary "        // ← エンティティにないカラム → 無視される
                + "FROM users ORDER BY id",
                User.class
        );

        // 余分カラム salary は無視され、正常に List<User> が返る
        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証②-B】createNativeQuery(sql, User.class) + 主キー欠落
     *            → 主キーがないとエラーになる（こちらが本当のエラーケース）
     * ─────────────────────────────────────────────────────────
     * エラーになるのは「余分カラムがある」場合ではなく
     * 「主キー（id）が SELECT に含まれていない」場合。
     * Hibernate はエンティティの同一性管理のために主キーが必須。
     * id が結果セットに存在しないと識別子を確定できず例外が発生する。
     *
     * 期待結果: org.hibernate.exception.SQLGrammarException
     *           または HibernateException（主キーが取得できない）
     * ─────────────────────────────────────────────────────────
     */
    @SuppressWarnings("unchecked")
    public List<User> findAllWithMissingPrimaryKey() {

        // id を SELECT から除外 → 主キーが取得できないためエラーになる
        Query query = em.createNativeQuery(
                "SELECT name, email, age, department "  // ← id がない
                + "FROM users ORDER BY name",
                User.class
        );

        // ★ この getResultList() で例外が発生することを確認する
        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証③】Named Native Query（result-set-mapping 紐付き）
     *          余分カラムを含む SQL でもマッピング定義がフィルタとして機能
     * ─────────────────────────────────────────────────────────
     * orm.xml の "UserDao.findAllWithExtraColumns" は
     * SQL に salary / created_at を含むが
     * result-set-mapping="UserDtoMapping" の <constructor-result> が
     * 5カラムのみを UserDto コンストラクタに渡す。
     * Java コード側は名前を指定するだけで余分カラムを意識しなくてよい。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllWithExtraColumns_NamedNativeQuery() {

        // orm.xml の <named-native-query name="UserDao.findAllWithExtraColumns">
        // SQL は salary / created_at を含むが result-set-mapping が自動フィルタ
        Query query = em.createNamedQuery("UserDao.findAllWithExtraColumns");

        return query.getResultList();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証④】Named Native Query + AS で全カラム明示 + email 欠落
     *          → <constructor-result> に <column name="email"> が定義されているため
     *             ResultSet に email が存在しないとエラーになる
     * ─────────────────────────────────────────────────────────
     * 検証③では「余分カラムは無視される（エラーにならない）」を確認した。
     * この検証④では逆に「欠落カラムはエラーになる」ことを確認する。
     *
     * orm.xml の "UserDao.findAllWithMissingEmailColumn" は
     * id/name/age/department を AS で明示しているが email を意図的に省略。
     * UserDtoMapping の <column name="email"> が ResultSet の email を
     * 参照しようとして Column not found 例外が発生する。
     *
     * 期待結果: 例外発生（Column 'email' not found または類似メッセージ）
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAllWithMissingEmailColumn_NamedNativeQuery() {

        // orm.xml の <named-native-query name="UserDao.findAllWithMissingEmailColumn">
        // SQL は email カラムを持たないが UserDtoMapping は email を要求する
        Query query = em.createNamedQuery("User.findAllWithMissingEmailColumn");

        // ★ この getResultList() で例外が発生することを確認する
        return query.getResultList();
    }
}
