package com.example.hibernate.transformer;

import org.hibernate.HibernateException;
import org.hibernate.transform.ResultTransformer;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================
 * SafeAliasToBeanResultTransformer
 * ============================================================
 * 目的:
 *   SQLカラム数 ＞ Entityフィールド数のケースに対応する
 *   カスタム ResultTransformer。
 *
 * 標準の AliasToBeanResultTransformer との違い:
 * ─────────────────────────────────────────────────────────────
 *   標準版:
 *     エイリアスに対応するセッターが Bean に存在しない場合
 *     → PropertyNotFoundException をスロー（アプリ停止）
 *
 *   SafeAliasToBeanResultTransformer:
 *     エイリアスに対応するセッターが Bean に存在しない場合
 *     → そのカラムを【スキップ】して処理を継続（例外なし）
 *
 * 動作の仕組み:
 *   1. 初回 transformTuple() 呼び出し時にリフレクションで
 *      対象クラスのセッター一覧を HashMap にキャッシュする
 *   2. 各エイリアスに対応するセッターが存在する場合のみ invoke()
 *   3. 存在しないエイリアスは静かにスキップする
 *
 * 使用例:
 *   // SQL に余分なカラム "salary" があっても UserDto にマッピングできる
 *   query.setResultTransformer(new SafeAliasToBeanResultTransformer(UserDto.class));
 * ============================================================
 */
public class SafeAliasToBeanResultTransformer implements ResultTransformer {

    // -----------------------------------------------------------
    // フィールド
    // -----------------------------------------------------------

    /** マッピング先の Bean クラス */
    private final Class<?> resultClass;

    /**
     * セッターのキャッシュ
     * key  : エイリアス名（小文字）
     * value: 対応する setter Method（存在しない場合は null を格納して再検索を防ぐ）
     *
     * Map<String, Method> の代わりに Method[] で持つ実装もあるが、
     * ここではエイリアス名をキーにした Map の方が可読性が高いため採用。
     */
    private Map<String, Method> setterCache;

    // -----------------------------------------------------------
    // コンストラクタ
    // -----------------------------------------------------------

    /**
     * @param resultClass マッピング先の Bean クラス（デフォルトコンストラクタが必要）
     */
    public SafeAliasToBeanResultTransformer(Class<?> resultClass) {
        this.resultClass = resultClass;
    }

    // -----------------------------------------------------------
    // ResultTransformer の実装
    // -----------------------------------------------------------

    /**
     * クエリ結果の1行（Object[]）を Bean インスタンスに変換する
     * ─────────────────────────────────────────────────────────
     * @param tuple   1行分の値の配列（各カラムの値）
     * @param aliases 各値に対応するエイリアス名の配列
     * @return        マッピングされた Bean インスタンス
     */
    @Override
    public Object transformTuple(Object[] tuple, String[] aliases) {

        // 初回呼び出し時にセッターをキャッシュする
        if (setterCache == null) {
            setterCache = buildSetterCache(resultClass, aliases, tuple);
        }

        try {
            // Bean のデフォルトコンストラクタでインスタンスを生成
            Object instance = resultClass.newInstance();

            for (int i = 0; i < aliases.length; i++) {
                String alias = aliases[i];

                // エイリアスが null または値が null の場合はスキップ
                if (alias == null) continue;

                // キャッシュからセッターを取得（null = セッターなし → スキップ）
                Method setter = setterCache.get(alias.toLowerCase());
                if (setter == null) continue;

                // セッターに値をセット
                setter.invoke(instance, tuple[i]);
            }

            return instance;

        } catch (Exception e) {
            throw new HibernateException(
                    resultClass.getName() + " のインスタンス生成または値のセットに失敗しました。", e);
        }
    }

    /**
     * クエリ結果全体のリストを変換する（そのまま返す）
     */
    @Override
    @SuppressWarnings("rawtypes")
    public List transformList(List collection) {
        return collection;
    }

    // -----------------------------------------------------------
    // プライベートメソッド
    // -----------------------------------------------------------

    /**
     * エイリアス名 → セッター の対応マップを構築する
     * ─────────────────────────────────────────────────────────
     * 処理の流れ:
     *   1. エイリアス名から期待されるセッター名を組み立てる
     *      例: "name" → "setName"
     *   2. Bean クラスのメソッド一覧からセッターを探す
     *   3. 見つかった場合はマップに登録
     *   4. 見つからない場合は警告ログを出してスキップ
     *      （標準版はここで PropertyNotFoundException をスロー）
     *
     * @param clazz   対象 Bean クラス
     * @param aliases エイリアス名の配列
     * @param tuple   値の配列（セッターの引数型決定に使用）
     * @return        エイリアス名（小文字） → セッター の Map
     */
    private Map<String, Method> buildSetterCache(Class<?> clazz, String[] aliases, Object[] tuple) {

        Map<String, Method> cache = new HashMap<>();

        for (int i = 0; i < aliases.length; i++) {
            String alias = aliases[i];
            if (alias == null) continue;

            // エイリアス名の先頭を大文字にして "setXxx" 形式のセッター名を組み立てる
            // 例: "userName" → "setUserName"
            String setterName = "set"
                    + Character.toUpperCase(alias.charAt(0))
                    + alias.substring(1);

            Method setter = findSetter(clazz, setterName, tuple[i]);

            if (setter != null) {
                // セッターが見つかった場合はキャッシュに登録
                cache.put(alias.toLowerCase(), setter);
            } else {
                // ★ ここが AliasToBeanResultTransformer との最大の違い ★
                // 標準版は PropertyNotFoundException をスローするが
                // SafeAlias版はログを出してスキップする
                System.out.println("[SafeAliasToBeanResultTransformer] "
                        + "スキップ: エイリアス \"" + alias + "\" に対応するセッター \""
                        + setterName + "\" が " + clazz.getSimpleName() + " に存在しません。");
            }
        }

        return cache;
    }

    /**
     * 指定セッター名に対応する Method をリフレクションで検索する
     * ─────────────────────────────────────────────────────────
     * 検索戦略:
     *   1. 値の実際の型でセッターを探す（完全一致）
     *   2. 見つからない場合は全メソッドから名前が一致するものを探す（型の緩い一致）
     *      → Hibernate が Integer/Long などの型を自動変換する場合に対応
     *
     * @param clazz      対象 Bean クラス
     * @param setterName セッターメソッド名（例: "setName"）
     * @param value      セットしようとしている値（型解決に使用）
     * @return           見つかった Method、または null
     */
    private Method findSetter(Class<?> clazz, String setterName, Object value) {

        // ① 値の型でそのまま検索
        if (value != null) {
            try {
                return clazz.getMethod(setterName, value.getClass());
            } catch (NoSuchMethodException e) {
                // 型が完全一致しない場合は次の方法で再検索
            }
        }

        // ② メソッド名が一致するセッターを名前のみで検索（引数型不問）
        for (Method method : clazz.getMethods()) {
            if (method.getName().equals(setterName)
                    && method.getParameterCount() == 1) {
                return method;
            }
        }

        // セッターが見つからなかった
        return null;
    }
}
