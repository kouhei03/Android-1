/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.formulareference.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class FormulaRepository(private val dao: FormulaDao) {
    val formulas: Flow<List<Formula>> = dao.getFormulas()
    suspend fun seedIfNeeded() {
        if (dao.count() == 0) dao.insertAll(listOf(
            Formula(category = "代数", title = "二次方程式", expression = "x = (-b ± √(b² - 4ac)) / 2a", description = "a ≠ 0 の二次方程式 ax² + bx + c = 0 の解"),
            Formula(category = "代数", title = "因数分解", expression = "(a + b)² = a² + 2ab + b²", description = "平方の展開公式"),
            Formula(category = "幾何", title = "円の面積", expression = "S = πr²", description = "半径 r の円の面積"),
            Formula(category = "幾何", title = "三平方の定理", expression = "c² = a² + b²", description = "直角三角形の斜辺 c と残りの辺"),
            Formula(category = "微積分", title = "微分のべき乗則", expression = "d/dx (xⁿ) = nxⁿ⁻¹", description = "x のべき乗の微分"),
            Formula(category = "確率", title = "平均", expression = "μ = Σxᵢ / n", description = "n個のデータの算術平均")
        ))
    }
    suspend fun insert(formula: Formula) = dao.insert(formula)
    suspend fun update(formula: Formula) = dao.update(formula)
    suspend fun delete(formula: Formula) = dao.delete(formula)
}
