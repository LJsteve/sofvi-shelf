# sofvi-shelf

[![Backend CI](https://github.com/LJsteve/sofvi-shelf/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/LJsteve/sofvi-shelf/actions/workflows/backend-ci.yml)

ソフビ（ソフトビニールフィギュア）のコレクションを管理するWebアプリです。

> 開発中です。現時点で実装済みなのは、API仕様、アイテムのCRUD API（入力チェック、共通エラーレスポンス）、バックエンドのCI、画面の雛形（Nuxt、仕様からの型生成）です。残りは「今後の予定」を参照してください。

## 作った理由
ソフビは作家・シリーズ・カラーの組み合わせが多く、手持ちや予約中のものを把握しづらいため、自分用の管理ツールとして作りました。
あわせて、業務では触れる機会の少ない技術（Ktor、Nuxt、スキーマファースト開発）を、設計からテスト・CI/CDまで一通り実践することを目的にしています。

## 構成

```mermaid
flowchart LR
    User[ブラウザ] --> Front[frontend<br/>Nuxt + TypeScript]
    Front -->|REST API| Back[backend<br/>Kotlin + Ktor]
    Back --> DB[(PostgreSQL)]
    Spec[openapi/openapi.yaml] -.型生成.-> Front
    Spec -.仕様テスト.-> Back
```

```
sofvi-shelf/
├── openapi/    # API仕様（openapi.yaml）
├── backend/    # Kotlin + Ktor（API）
├── frontend/   # Nuxt + TypeScript（画面）※雛形のみ
├── docker-compose.yml
├── .env.example
└── .github/workflows/   # CI（GitHub Actions）
```

## 技術スタック
| 領域 | 技術 |
|---|---|
| バックエンド | Kotlin, Ktor, Exposed, Koin, kotlinx.serialization, Flyway, HikariCP |
| フロントエンド | Nuxt, TypeScript, Pinia, openapi-typescript |
| DB | PostgreSQL |
| テスト | Kotest, MockK, Testcontainers, Ktor testApplication, swagger-request-validator / Vitest, @nuxt/test-utils |
| 静的解析 | ktlint, detekt / ESLint, Prettier |
| ビルド | Gradle（Kotlin DSL + Version Catalog） |
| 環境 | Docker Compose |

## 技術選定の理由
- **Ktor**：業務ではSpring Bootを使っているため、あえてKotlinネイティブでコルーチン前提のフレームワークを選び、DIやレイヤー構成を自分で組み立てる経験を積むため。
- **スキーマファースト（OpenAPI）**：API仕様を `openapi.yaml` に一本化し、フロントの型を自動生成することで、画面とAPIの型ずれをなくすため。
- **Testcontainers**：本番と同じPostgreSQLを使って統合テストを行い、H2などとの挙動差によるバグを防ぐため。
- **Nuxt**：ルーティングやデータ取得の仕組みが揃っており、少ないコードで画面を作れるため。

## ローカルでの起動方法
必要なもの：Docker / Docker Compose、JDK 25（バックエンドの実行・テスト用）、Node.js 26（画面の実行・テスト用）

```bash
cp .env.example .env
docker compose up -d db
```

PostgreSQL が `localhost:5432` で起動します（接続情報は `.env` で変更できます）。

```bash
cd backend
./gradlew run
```

API が `http://localhost:8080` で起動し、起動時にDBマイグレーション（Flyway）が適用されます。動作確認：

```bash
curl http://localhost:8080/health
```

バックエンドの接続先は環境変数 `DB_URL` / `DB_USER` / `DB_PASSWORD` で変更できます。未設定の場合は `docker-compose.yml` の既定値に接続します。

画面の開発サーバー（現在は雛形で、APIとはまだ接続していません）：

```bash
cd frontend
npm ci
npm run dev
```

画面は `http://localhost:3000` で起動します。

## API
API仕様は [`openapi/openapi.yaml`](openapi/openapi.yaml) が正です。コレクションアイテムのCRUD（一覧・取得・登録・更新・削除）を実装しています。

| メソッド | パス | 内容 | 状況 |
|---|---|---|---|
| GET | `/items` | 一覧取得（`status`・`maker` で絞り込み、`page`・`size` でページング。登録の新しい順） | 実装済み |
| GET | `/items/{id}` | 1件取得（存在しなければ `404`） | 実装済み |
| POST | `/items` | アイテム登録（`201` で登録内容を返す） | 実装済み |
| PUT | `/items/{id}` | 更新（全項目の置き換え。存在しなければ `404`） | 実装済み |
| DELETE | `/items/{id}` | 削除（`204`。存在しなければ `404`） | 実装済み |

```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Sample Kaiju", "status": "OWNED"}'
```

```bash
curl "http://localhost:8080/items?status=OWNED&page=1&size=20"
curl http://localhost:8080/items/1
curl -X PUT http://localhost:8080/items/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Sample Kaiju", "status": "RESERVED"}'
curl -X DELETE http://localhost:8080/items/1
```

エラーは共通の形式（`code`・`message`・`details`）で返します。入力エラーは `400`、存在しないアイテムは `404`、`Content-Type` が JSON でない場合は `415`、想定外のエラーは `500` です。

```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{"name": "", "status": "OWNED"}'
```

## テスト
```bash
cd backend
./gradlew build
```

ビルド・テスト・静的解析（ktlint、detekt）をまとめて実行します。DBを使うテストは Testcontainers でPostgreSQLを起動するため、Docker が起動している必要があります。

`OpenApiConformanceTest` は、実際のAPIの応答（ステータス・ヘッダー・本文）が `openapi/openapi.yaml` の定義どおりであることを、全エンドポイントの正常系・エラー系で確認します。仕様を変えると、このテストが再実行されます。

画面側：

```bash
cd frontend
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

APIの型（`frontend/app/types/api.d.ts`）は `openapi/openapi.yaml` から生成します。仕様を変えたら再生成してコミットします。

```bash
cd frontend
npm run generate:api
```

## 開発の進め方
- **トランクベース開発**：`main` を常にリリース可能な状態に保ち、短命ブランチ（1日以内）からPRでマージ
- **squash merge**：1PR＝`main` の1コミット。PRタイトルは Conventional Commits 形式
- **CI**：push（`main`）とPRごとに、バックエンドのビルド・テスト・静的解析を GitHub Actions で実行

## 今後の予定
- [ ] フロントエンドのCI（lint・型チェック・テスト）
- [ ] 画面（Nuxt + TypeScript、Pinia）：一覧・登録・編集・削除
- [ ] `docker compose up` だけでAPI・画面・DBが起動する構成
- [ ] LICENSE
- [ ] TerraformによるAWS環境の構築
- [ ] 認証（ログイン）
- [ ] 画像アップロード（S3）
- [ ] Androidクライアント（Kotlin / Jetpack Compose）
