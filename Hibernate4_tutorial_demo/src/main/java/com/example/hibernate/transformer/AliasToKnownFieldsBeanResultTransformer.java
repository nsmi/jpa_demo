package com.example.hibernate.transformer;

import org.hibernate.transform.AliasToBeanResultTransformer;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * ============================================================
 * AliasToKnownFieldsBeanResultTransformer
 * ============================================================
 * 目的:
 *   SQLカラム数 ＞ DTOフィールド数 のケースで
 *   DTOに存在するフィールドのみをマッピングする ResultTransformer。
 *
 * 設計方針:
 *   AliasToBeanResultTransformer を継承し、
 *   transformTuple() をオーバーライドして
 *   親クラスに渡す tuple / aliases を事前にフィルタリングする。
 *
 *   SafeAliasToBeanResultTransformer との違い:
 *   ┌─────────────────────────────────────────────────────────┐
 *   │ Safe版: ResultTransformer をゼロから実装（親クラスなし）   │
 *   │ 本クラス: AliasToBeanResultTransformer を継承して拡張     │
 *   │          → 親クラスの実績あるマッピングロジックを再利用    │
 *   └─────────────────────────────────────────────────────────┘
 *
 * 動作の流れ:
 *   1. コンストラクタでDTOの全フィールド名を Set（targetAli）に格納
 *   2. transformTuple() で aliases を走査
 *   3. targetAli に含まれるエイリアスのみ抽出（フィルタリング）
 *   4. フィルタ済みの tuple / aliases を super.transformTuple() に委譲
 *      → 親クラスが setXxx() を呼んでDTOに値をセット
 * ============================================================
 */
public class AliasToKnownFieldsBeanResultTransformer extends AliasToBeanResultTransformer {

    private static final long serialVersionUID = 1L;

    // -----------------------------------------------------------
    // ① DTOのフィールド名を保持する Set
    //    key: フィールド名（小文字）
    //    例: UserDto が id, name, email, age, department を持つ場合
    //        → {"id", "name", "email", "age", "department"}
    // -----------------------------------------------------------
    private final Set<String> targetAli;

    // -----------------------------------------------------------
    // コンストラクタ
    // -----------------------------------------------------------

    /**
     * @param targetClass マッピング先DTOクラス
     */
    public AliasToKnownFieldsBeanResultTransformer(Class<?> targetClass) {
        super(targetClass);

        targetAli = new HashSet<>();

        // ② DTOの全フィールド名を Set に追加する
        //    getDeclaredFields(): そのクラスで宣言されたフィールドのみ取得
        //                        （スーパークラスのフィールドは含まない）
        //    フィールド名は小文字で統一して大文字小文字の揺れを吸収する
        for (Field f : targetClass.getDeclaredFields()) {
            targetAli.add(f.getName().toLowerCase());
        }

        System.out.println("[AliasToKnownFieldsBeanResultTransformer] "
                + "対象フィールド: " + targetAli);
    }

    // -----------------------------------------------------------
    // オーバーライド
    // -----------------------------------------------------------

    /**
     * ③ クエリ結果の1行を DTOインスタンスに変換する
     * ─────────────────────────────────────────────────────────
     * 処理の流れ:
     *   1. aliases を走査して targetAli に含まれるものだけ抽出
     *   2. 対応する tuple の値も合わせて抽出
     *   3. フィルタ済みの配列を super.transformTuple() に委譲
     *      → 親クラス（AliasToBeanResultTransformer）がセッターを呼ぶ
     *
     * @param tuple   1行分の値の配列（全カラム）
     * @param aliases 各値のエイリアス名の配列（全カラム）
     * @return        DTOにマッピング済みのインスタンス
     */
    @Override
    public Object transformTuple(Object[] tuple, String[] aliases) {

        // フィルタ後の値・エイリアス格納用（最大でも元の配列と同サイズ）
        Object[] filteredTuple   = new Object[aliases.length];
        String[] filteredAliases = new String[aliases.length];
        int count = 0;

        for (int i = 0; i < aliases.length; i++) {
            String alias = aliases[i];

            // null エイリアスはスキップ
            if (alias == null) continue;

            // ④ targetAli に含まれるエイリアスのみ残す
            //    大文字小文字を区別しないよう小文字に統一して比較
            if (targetAli.contains(alias.toLowerCase())) {
                filteredTuple[count]   = tuple[i];
                filteredAliases[count] = alias;
                count++;
            } else {
                // DTOに存在しないカラムはスキップ（ログ出力）
                System.out.println("[AliasToKnownFieldsBeanResultTransformer] "
                        + "スキップ: \"" + alias + "\" は "
                        + "DTOフィールドに存在しません。");
            }
        }

        // ⑤ 実際にフィルタされたサイズに合わせて配列を切り詰める
        Object[] finalTuple   = Arrays.copyOf(filteredTuple,   count);
        String[] finalAliases = Arrays.copyOf(filteredAliases, count);

        // ⑥ フィルタ済み配列を親クラスのマッピングロジックに委譲
        //    親クラスが finalAliases の各エイリアスに対応する setXxx() を呼ぶ
        return super.transformTuple(finalTuple, finalAliases);
    }
}
