# プライバシーポリシー — InkMatrix

**発効日:** 2026年12月27日  
**開発元:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**連絡先:** maanindersinghsidhu@gmail.com  
**オンラインポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. オフラインファースト & ゼロトラッキング
InkMatrixは、アパレルのサイズ別見積もり、シルクスクリーン/刺繍の原価計算、作業指示書・CSV出力において、デフォルトで100%オフラインで動作します。**広告は一切表示せず**、第三者の広告SDKや行動追跡トラッカーも**一切含みません**。

## 2. ローカルに保存されるデータ
見積もり、ボディ価格、パントンステーションのプリセット、工房の時間あたりレート設定は、Android RoomおよびDataStore Preferencesを使用してデバイス上にローカル保存されます。

## 3. オプションのクラウド同期 & Googleサインイン
設定でGoogleサインインを選択した場合、InkMatrixはGoogle Credential Manager、分離されたFirebase Authenticationテナント (`ink-matrix-bkdes`)、および専用のCloud Firestoreデータベース (`ink-matrix`) を使用して、`/users/{uid}/` 配下にご自身のお見積もりデータをバックアップ・同期します。

## 4. アートワーク仕様AI (Gemini 2.5 Flash)
AI見積もりのために明示的にモックアップ画像を選択した場合、選択された画像は、色分解とステッチの推定値のみを返すために Firebase AI Logic (`gemini-2.5-flash`) を介して処理されます。オフライン時は、ネットワーク送信なしでローカルのヒューリスティックカラー解析を実行します。

## 5. 購入とデータ削除
アプリ内サブスクリプションおよび永続ライセンスの購入は Google Play Billingによって処理されます。ローカルデータを削除するには、アプリをアンインストールするか、カタログタブ内で保存済みの見積もりを削除してください。クラウドデータの削除をリクエストするには、`maanindersinghsidhu@gmail.com` までご連絡ください。
