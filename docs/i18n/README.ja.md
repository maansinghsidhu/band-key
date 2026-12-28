# BandKey — 戦術RFフィールドマニュアル &amp; FCCアマチュア無線試験対策

**BandKey**（`com.northfield.bandkey`）は、**Northfield Software LTD**が開発した、100%オフライン対応のアマチュア無線試験ワークブック、インタラクティブ回路図トレーナー、ダイポール/給電線計算機、およびITU/ARRLバンドプランアトラスです。

## 主な機能

### 充実した無料版（100%オフライン、広告・強制ログインなし）
- **完全なテクニシャン・一般・上級試験ドリル**：FCC NCVEC公式問題プールを使用した、ライトナー方式に基づく弱点サブエレメント集中ドリル。
- **インタラクティブ回路図インスペクター**：ベクトルRLC共振、π型マッチング、NPNエミッタ接地、ブリッジ整流器、ローパスフィルター、方向性SWRカプラーなどの図解とタップ可能な部品解説。
- **インタラクティブ・バンドプラン・スペクトラムルーラー**：160m〜70cmのタッチ操作可能なスペクトラムルーラー。免許級、モード（CW、データ/FT8、SSB、FM）、周波数でフィルタリング可能。
- **ダイポール＆給電線ラボ**：半波長（`468 / f_MHz`）および1/4波長（`234 / f_MHz`）の形状ビジュアライザー。RG-58、RG-8X、RG-213、LMR-400、450Ωラダーラインの減衰量・SWR不整合ERP計算を統合。
- **毎日のFCC無線クイズ通知**：アプリを開かずに通知シェードから直接A/B/C/Dに解答。
- **プレーンテキスト、CSV、JSONバックアップ**：数式インジェクション対策済みのポータブル学習ログ。

### BandKey Pro（Google Play課金）
- **Gemini 2.5 Flash RFコンセプトチューター**：間違えた問題に対する構造化されたフィールド比例、ステップバイステップのオーム/デシベル計算、記憶のコツ。
- **印刷可能なPDF診断パケット**：Android共有シートを介したサブエレメント合格準備状況やダイポール仕様書のエクスポート。
- **オプションのマルチデバイス・クラウド同期**：テナントスコープのGoogleサインイン ＋ Cloud Firestoreバックアップ。
- **カスタム弱点ドリル生成**：74%のFCC合格ラインを下回るサブエレメントに特化したトレーニング。

## ビルド方法（GitHub Actions / Gradle）
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## プライバシー
詳細は[プライバシーポリシー](PRIVACY_POLICY.md)または `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key` をご覧ください。
