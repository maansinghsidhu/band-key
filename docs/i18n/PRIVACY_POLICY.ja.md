# プライバシーポリシー — BandKey（`com.northfield.bandkey`）

**発効日：** 2026年12月28日  
**提供者：** Northfield Software LTD（開発者：Maani Singh）  
**登録住所：** 89 Queens Head Road, Birmingham, UK  
**連絡先：** `maanindersinghsidhu@gmail.com`

## 1. オフラインファーストと強制アカウントの排除
BandKeyの主要なFCC試験ドリル、ベクトル回路図、バンドプランアトラス、ダイポール/SWR計算機、毎日のクイズ通知は、RoomおよびAndroid DataStoreを使用して100%デバイス上でローカルに動作します。学習にアカウント作成やインターネット接続は必要ありません。

## 2. オプションのGoogleサインインとCloud Firestore同期
設定画面でGoogleサインインをオプション選択し、試験の受験履歴、弱いサブエレメント、AIチューターのノート、保存されたアンテナ設計をデバイス間で同期する場合：
- 認証はGoogle Credential ManagerおよびFirebase Authentication（`fleet-04-maani`、テナント `band-key-vwwzu`）を介して処理されます。
- 同期されたデータは、Cloud Firestore（`band-key`）内のお客様のプライベートユーザー文書（`/users/{uid}/...`）の下に厳重に保管されます。
- 広告主や第三者のデータブローカーにお客様の個人情報を販売、貸与、共有することは一切ありません。

## 3. オプションのGemini AI RFコンセプトチューター
**Gemini RFチューターに質問**をタップすると、選択された公開FCC問題のテキスト、サブエレメントコード、回路図のタイトルのみがFirebase AI Logic（`gemini-2.5-flash`）に送信され、RF解説が生成されます。AIプロンプトに個人の身元情報は含まれません。

## 4. 決済とGoogle Play Billing
サブスクリプションおよび買い切りプランの購入は、Google Play Billingによって直接処理されます。Northfield Software LTDがクレジットカード番号や銀行口座情報を取得・保存することはありません。

## 5. 権限とデータの削除
BandKeyは、機密性の高いランタイム権限（カメラ、位置情報、マイク、連絡先など）を一切要求しません。通知権限（`POST_NOTIFICATIONS`）は毎日のクイズアクションにのみ使用され、完全に任意です。いつでもサインアウト、ローカル学習記録のエクスポート/削除、または `maanindersinghsidhu@gmail.com` へのメール送信によるクラウドデータの削除依頼を行うことができます。
