package com.example.hibernate.dao;

import java.util.List;

import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.transform.AliasToBeanResultTransformer;
import org.hibernate.type.IntegerType;
import org.hibernate.type.LongType;
import org.hibernate.type.StringType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.hibernate.dto.UserDto;
import com.example.hibernate.entity.User;
import com.example.hibernate.transformer.AliasToKnownFieldsBeanResultTransformer;
import com.example.hibernate.transformer.SafeAliasToBeanResultTransformer;

/**
 * ============================================================
 * UserDaoImpl - DAO実装クラス（このチュートリアルのメイン）
 * ============================================================
 * 役割:
 *   UserDaoインターフェースを実装し、Hibernateを使って
 *   実際のDB操作を行う。
 *
 *   ★ このクラスの最大の目的 ★
 *     session.createQuery() → Query#setResultTransformer(AliasToBeanResultTransformer)
 *     の使い方を理解すること。
 *
 * @Repository アノテーションについて:
 *   - @Component の特殊版（DAOに使用する）
 *   - Spring DIコンテナにこのクラスをBeanとして登録する
 *   - Hibernate/JPA例外をSpringのDataAccessExceptionに変換する機能も持つ
 * ============================================================
 */
@Repository
public class UserDaoImpl implements UserDao {

    /**
     * SessionFactory の注入
     * ─────────────────────────────────────────────────────────
     * SessionFactory:
     *   Hibernateの中核クラス。
     *   アプリ起動時に1度だけ生成され、Session（DB接続）を生み出す工場。
     *   スレッドセーフなので複数スレッドで共有できる。
     *
     * @Autowired:
     *   applicationContext.xml で定義した "sessionFactory" Beanを
     *   Springが自動で注入する。
     * ─────────────────────────────────────────────────────────
     */
    @Autowired
    private SessionFactory sessionFactory;

    /**
     * 現在のトランザクションに紐付いたSessionを取得するヘルパーメソッド
     * ─────────────────────────────────────────────────────────
     * sessionFactory.getCurrentSession() の意味:
     *   現在のスレッド/トランザクションに紐付いた Session を返す。
     *   @Transactional が開いたトランザクションの中でのみ有効。
     *   同一トランザクション内では何度呼んでも同じSessionが返る。
     *
     * vs openSession():
     *   openSession()は常に新しいSessionを生成する。
     *   明示的にclose()が必要。通常はgetCurrentSession()を使う。
     * ─────────────────────────────────────────────────────────
     */
    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    // =========================================================
    // 基本的なCRUD操作（参考）
    // =========================================================

    /**
     * ユーザーを新規保存する
     * session.save() は INSERT SQLを発行し、生成されたIDをエンティティにセットする
     */
    @Override
    public void save(User user) {
        getSession().save(user);
    }

    /**
     * IDでユーザーを1件取得する
     * session.get() は即時にSELECT SQLを発行する（nullの場合nullを返す）
     * ※ session.load() は遅延ロード（プロキシを返す）
     */
    @Override
    public User findById(Long id) {
        return (User) getSession().get(User.class, id);
    }

    /**
     * 全ユーザーをEntityリストで取得する（通常のHQLクエリ）
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<User> findAll() {
        // HQL（Hibernate Query Language）
        // SQLとの違い: テーブル名の代わりにクラス名を使う
        // "FROM User" は "SELECT * FROM users" に相当
        return getSession()
                .createQuery("FROM User ORDER BY id")
                .list();
    }

    // =========================================================
    // ★★★ AliasToBeanResultTransformer を使ったクエリ ★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント①】
     * HQLで AliasToBeanResultTransformer を使って
     * クエリ結果を直接 UserDto にマッピングする
     * ─────────────────────────────────────────────────────────
     *
     * AliasToBeanResultTransformer の仕組み:
     *   1. Hibernateがクエリ実行 → 各行を Object[] として取得
     *   2. 各 Object[] の要素に付いたエイリアス（AS句で指定）を確認
     *   3. エイリアス名に対応するセッター（setXxx）をDTOクラスで探す
     *   4. セッターに値をセットしてDTOインスタンスを構築
     *   5. 構築したDTOを List に追加して返す
     *
     * HQL の書き方ポイント:
     *   SELECT u.id AS id          → UserDto.setId()    に入る
     *          u.name AS name      → UserDto.setName()  に入る
     *          u.email AS email    → UserDto.setEmail() に入る
     *          u.age AS age        → UserDto.setAge()   に入る
     *          u.department AS department → UserDto.setDepartment() に入る
     *   FROM User u
     *
     *   ※ "AS" で付けるエイリアス名とDTOのフィールド名を一致させる必要がある
     *   ※ 全カラムを "u.*" のようにまとめて書くことはできない（エイリアスが必要）
     *   ※ クラス名ではなくフィールド名で書く（"users" ではなく "User"）
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDto() {

        // ─── ① Session からクエリを作成 ───────────────────────
        // session.createQuery(hql) で HQL クエリオブジェクトを生成する
        // 引数は HQL文字列（テーブル名ではなくエンティティクラス名を使う）
        Query query = getSession().createQuery(
                "SELECT "
                + "  u.id         AS id, "       // エイリアス "id"  → UserDto.setId()
                + "  u.name       AS name, "     // エイリアス "name" → UserDto.setName()

                + "  u.age        AS age, "      // エイリアス "age"  → UserDto.setAge()
                + "  u.department AS department " // エイリアス "department" → UserDto.setDepartment()
                + "FROM User u "
                + "ORDER BY u.id"
        );

        // ─── ② ResultTransformer をセット ──────────────────────
        // setResultTransformer(ResultTransformer transformer) の役割:
        //   クエリ結果の各行（Object[]）をどのオブジェクトに変換するかを指定する。
        //
        // AliasToBeanResultTransformer(Class targetClass) の引数:
        //   変換先のクラスオブジェクト（.class で渡す）
        //   このクラスのデフォルトコンストラクタが呼ばれてインスタンスが生成される
        //
        // ※ setResultTransformer は Hibernate 5.2 で非推奨になったが
        //   Hibernate 4.x では現役のAPI
        query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        // ─── ③ クエリ実行 ──────────────────────────────────────
        // query.list() で SELECT を実行し、ResultTransformerで変換済みの
        // List<UserDto> を返す
        // ※ @SuppressWarnings("unchecked") は unchecked cast の警告抑制
        return query.list();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント②】
     * パラメータバインディング + AliasToBeanResultTransformer
     * ─────────────────────────────────────────────────────────
     * WHERE句に条件を追加し、パラメータを動的にバインドする例。
     *
     * setParameter("パラメータ名", 値) の仕組み:
     *   HQL中の :department（コロン+名前）がプレースホルダー。
     *   PreparedStatementのバインドと同等で SQLインジェクション対策になる。
     *   ❌ 悪い例: "WHERE u.department = '" + department + "'"  （SQLインジェクション危険）
     *   ✅ 良い例: "WHERE u.department = :department" + setParameter(...)
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDto(String department) {

        Query query = getSession().createQuery(
                "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department "
                + "FROM User u "
                + "WHERE u.department = :department "  // :department がプレースホルダー
                + "ORDER BY u.name"
        );

        // 名前付きパラメータにバインド
        // ":department" プレースホルダーに引数の値をセット
        query.setParameter("department", department);

        // ResultTransformerをセット（同様）
        query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        return query.list();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント③】
     * Native SQL（生SQL）でも AliasToBeanResultTransformer を使う
     * ─────────────────────────────────────────────────────────
     * 問題の背景:
     *   createSQLQuery() を使った場合、エイリアス名は
     *   HibernateではなくDBドライバ（H2等）が返す。
     *   H2はカラム名・エイリアスを大文字に正規化して返すため
     *   "AS id" が "ID" として渡されてくる。
     *   AliasToBeanResultTransformer は "ID" からセッター "setID()" を
     *   探すが、UserDto には setId() しかないため例外になる。
     *
     * 修正方法① addScalar() でエイリアスをHibernate側で明示定義（★推奨）:
     *   SQLQuery#addScalar(alias, type) を呼ぶことで、
     *   DBドライバが返すカラム名を無視して Hibernate 側で
     *   エイリアス名と型を上書き定義できる。
     *   → AliasToBeanResultTransformer に渡るエイリアスが
     *      必ず小文字の "id", "name" ... になるため setId() が正しく呼ばれる。
     *
     * addScalar(String columnAlias, Type type) の引数:
     *   columnAlias : Hibernate が使用するエイリアス名（DTOセッターと対応させる）
     *   type        : HibernateのTypeオブジェクト（Java型とJDBC型のマッピング）
     *                 LongType.INSTANCE    → long/Long
     *                 StringType.INSTANCE  → String
     *                 IntegerType.INSTANCE → int/Integer
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNativeSql() {

        // ─── ① SQLQuery型で受け取る（addScalar()はSQLQueryのメソッドのため） ───
        // createSQLQuery() の戻り値は SQLQuery（Query のサブインターフェース）
        SQLQuery sqlQuery = getSession().createSQLQuery(
                "SELECT "
                + "  id, "          // AS句は不要（addScalar側でエイリアスを定義する）
                + "  name, "
                + "  email, "
                + "  age, "
                + "  department "
                + "FROM users "
                + "ORDER BY id"
        );

        // ─── ② addScalar() でカラムごとにエイリアスと型を明示定義 ──────────
        // これにより DB側の大文字変換を回避できる。
        // 第1引数のエイリアス名が UserDto のセッター名と一致する必要がある。
        sqlQuery.addScalar("id",         LongType.INSTANCE);     // → UserDto.setId()
        sqlQuery.addScalar("name",       StringType.INSTANCE);   // → UserDto.setName()
        sqlQuery.addScalar("email",      StringType.INSTANCE);   // → UserDto.setEmail()
        sqlQuery.addScalar("age",        IntegerType.INSTANCE);  // → UserDto.setAge()
        sqlQuery.addScalar("department", StringType.INSTANCE);   // → UserDto.setDepartment()

        // ─── ③ ResultTransformer をセット（HQLの場合と同様） ────────────────
        sqlQuery.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        return sqlQuery.list();
    }

    // =========================================================
    // ★★★ getNamedQuery() を使ったパターン ★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント④】
     * getNamedQuery() で Named Query を取得し DTO にマッピングする
     * ─────────────────────────────────────────────────────────
     *
     * session.getNamedQuery(String queryName) とは:
     *   hbm.xml の <query name="..."> または
     *   @NamedQuery アノテーションで事前定義したクエリを
     *   名前で取得するメソッド。
     *
     * 戻り値は通常の Query オブジェクトなので
     * setParameter() / setResultTransformer() / list() が
     * createQuery() の場合と全く同じように使える。
     *
     * createQuery() との違い:
     *   createQuery(hql)   → 呼び出し時にHQL文字列を渡す（コードにHQL直書き）
     *   getNamedQuery(name)→ 呼び出し時は名前だけ（HQLはhbm.xmlに定義済み）
     *
     * SessionFactory 起動時の挙動:
     *   getNamedQuery() で使うクエリは SessionFactory 初期化時に
     *   パースされてキャッシュされる。
     *   → タイポや構文エラーをアプリ起動時点で検出できる（早期発見）
     *   → 実行のたびにパースしないのでパフォーマンスも向上
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllAsDtoByNamedQuery() {

        // ─── ① getNamedQuery() でクエリ名を指定して Query を取得 ─────────────
        // 引数は hbm.xml の <query name="User.findAllAsDto"> の name属性値
        // createQuery() と同じ Query 型が返るため、以降の操作は全く同じ
        Query query = getSession().getNamedQuery("User.findAllAsDto");

        // ─── ② setResultTransformer でDTOへの変換を設定 ──────────────────────
        // Named Query は HQL なので HQL同様にエイリアスが小文字で返る
        // → AliasToBeanResultTransformer がそのまま使える（addScalar不要）
        query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        // ─── ③ クエリ実行 ────────────────────────────────────────────────────
        return query.list();
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【メイン学習ポイント⑤】
     * getNamedQuery() + setParameter() でパラメータをバインドする
     * ─────────────────────────────────────────────────────────
     * Named Query 内に定義した :department プレースホルダーに
     * 動的な値をバインドしてから実行する。
     * createQuery() + setParameter() の場合と全く同じ書き方で使える。
     * ─────────────────────────────────────────────────────────
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<UserDto> findByDepartmentAsDtoByNamedQuery(String department) {

        // hbm.xml の <query name="User.findByDepartmentAsDto"> を取得
        Query query = getSession().getNamedQuery("User.findByDepartmentAsDto");

        // Named Query 内の :department プレースホルダーに値をバインド
        query.setParameter("department", department);

        // ResultTransformer をセット
        query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        return query.list();
    }

    // =========================================================
    // ★★★ SQLカラム数 ＞ Entityフィールド数 の検証 ★★★
    // =========================================================

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証①】標準の AliasToBeanResultTransformer で余分カラムを混ぜる
     * ─────────────────────────────────────────────────────────
     * SQL に UserDto にないカラム（salary, createdAt）を追加する。
     * → PropertyNotFoundException がスローされることを確認する。
     *
     * 期待結果:
     *   org.hibernate.PropertyNotFoundException:
     *     Could not find setter for salary on class UserDto
     * ─────────────────────────────────────────────────────────
     */
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllWithExtraColumns_StandardTransformer() {

        // SQL に UserDto が持たない "salary" と "created_at" を追加
        Query query = getSession().createQuery(
                "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department, "
                + "  0            AS salary, "     // ← UserDto にフィールドなし
                + "  u.id         AS createdAt "   // ← UserDto にフィールドなし
                + "FROM User u "
                + "ORDER BY u.id"
        );

        // ★ 標準版: salary / createdAt のセッターが見つからず PropertyNotFoundException
        query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class));

        return query.list();  // ← ここで例外発生
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証②】SafeAliasToBeanResultTransformer で余分カラムをスキップする
     * ─────────────────────────────────────────────────────────
     * 同じ SQL でも SafeAliasToBeanResultTransformer を使うと
     * 余分カラムが静かにスキップされ、例外なくマッピングされる。
     *
     * 期待結果:
     *   salary, createdAt はスキップのログが出力され
     *   UserDto の id/name/email/age/department だけがセットされる。
     * ─────────────────────────────────────────────────────────
     */
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllWithExtraColumns_SafeTransformer() {

        Query query = getSession().createQuery(
                "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department, "
                + "  0            AS salary, "     // ← UserDto にフィールドなし → スキップ
                + "  u.id         AS createdAt "   // ← UserDto にフィールドなし → スキップ
                + "FROM User u "
                + "ORDER BY u.id"
        );

        // ★ Safe版: セッターがないカラムはスキップ、例外なし
        query.setResultTransformer(new SafeAliasToBeanResultTransformer(UserDto.class));

        return query.list();  // ← 正常に List<UserDto> が返る
    }

    /**
     * ─────────────────────────────────────────────────────────
     * 【検証③】AliasToKnownFieldsBeanResultTransformer
     *          DTOに存在するフィールドのみをマッピングする
     * ─────────────────────────────────────────────────────────
     * AliasToBeanResultTransformer を継承した実装。
     * コンストラクタで DTOのフィールド名を Set に登録し、
     * transformTuple() でフィルタしてから super に委譲する。
     *
     * Safe版との違い:
     *   Safe版   → ResultTransformer をゼロから実装
     *   本クラス → 親クラスのマッピングロジックを再利用（継承）
     * ─────────────────────────────────────────────────────────
     */
    @SuppressWarnings("unchecked")
    public List<UserDto> findAllWithExtraColumns_KnownFieldsTransformer() {

        Query query = getSession().createQuery(
                "SELECT "
                + "  u.id         AS id, "
                + "  u.name       AS name, "
                + "  u.email      AS email, "
                + "  u.age        AS age, "
                + "  u.department AS department, "
                + "  0            AS salary, "     // ← DTOにフィールドなし → スキップ
                + "  u.id         AS createdAt "   // ← DTOにフィールドなし → スキップ
                + "FROM User u "
                + "ORDER BY u.id"
        );

        // ★ AliasToKnownFieldsBeanResultTransformer を使用
        //    コンストラクタで UserDto のフィールド名 Set を構築
        //    → salary / createdAt はフィルタされて super には渡らない
        query.setResultTransformer(
                new AliasToKnownFieldsBeanResultTransformer(UserDto.class));

        return query.list();
    }
}
