# FastUseUtils

低 TPS 時の操作感の改善と、椅子などの便利機能を追加する Paper / Spigot 用プラグインです。

## 動作環境

- Minecraft 1.20.4 以降（7.3 は Paper 26.3 で動作確認済み）
- [EcoFramework](https://github.com/ecolight15/EcoFramework) 0.29 以降

## 導入

1. [Releases](https://github.com/sk7z-xyz/FastUseUtils/releases) から jar をダウンロードする
2. EcoFramework と一緒に `plugins` フォルダに配置する
3. サーバーを再起動する

更新時は、旧版の jar を削除してから配置してください。

## 機能

| 機能 | 内容 |
|---|---|
| 攻撃 | TPS が低下しているとき、攻撃速度を `20 / TPS` 倍に補正する（上限 4.75 倍）。補正は攻撃時に更新される |
| 弓 | 弓を引いて約 1 秒経過すると音で知らせる |
| エリトラ | エリトラを装備し、空中でロケット花火を右クリックすると滑空を開始する |
| 椅子 | 階段（下付き）またはカーペットを右クリックすると座る。スニークで降りる |
| 頭 | プレイヤーの頭をメインハンドに持ち、スニークせずに他のプレイヤーを右クリックすると、手持ちの頭がすべてそのプレイヤーのものに変わる |
| 時刻同期 | ゲーム内の時刻を実時間に合わせる。実時間の毎時 0 分、20 分、40 分がゲーム内の 1 日の始まりになる |

- 椅子は、オフハンドが空であれば、剣や斧など右クリックで使用しないアイテムを持っていても座れる。真上に固形ブロックがある場合や、他のプレイヤーが座っている場合は座れない
- 時刻同期は、実時間から求めた時刻より遅れているワールドだけを進める。有効な間は、ベッドや `/time set` で時刻を変えても実時間の時刻まで進められる。26.3 のネザーのように時刻を変更できないワールドは対象外になる

## コマンド

| コマンド | 内容 | 権限 |
|---|---|---|
| `/fu conf info` | 自分の設定を表示する | `fastuse.conf` |
| `/fu conf <attack\|bow\|glide> [true\|false]` | 攻撃、弓、エリトラの機能を個人ごとに切り替える。値を省略すると現在の設定を表示する | `fastuse.conf` |
| `/fu status` | ワールドごと、プレイヤー周辺ごとの生物の数などを表示する（アイテムなどは含まない）。プレイヤー周辺の集計は約 1 秒で打ち切る | `fastuse.serverStatus` |
| `/fu timesync [true\|false]` | 時刻同期を一時的に切り替える。値を省略すると現在の設定を表示する | `fastuse.timesync` |

- プレイヤーが実行する場合は、各権限に加えて `fastuse` も必要
- 権限を設定していない場合は、OP のみ実行できる
- `/fu conf` はプレイヤーのみ実行できる
- `/fu conf attack` の変更は、次の攻撃時に反映される
- `/fu conf` と `/fu timesync` の変更は、サーバーを再起動すると元に戻る
- 機能の利用に権限は不要

## 設定

`plugins/FastUseUtils/config.yml`

```yaml
time_sync:
  enable: false
time_sync_init:
  enable: false
```

| 項目 | 内容 |
|---|---|
| `time_sync.enable` | 時刻を常に同期する |
| `time_sync_init.enable` | 起動時に 1 回だけ同期する。時刻が進んでいるワールドは変更しない。`time_sync.enable` が `true` の場合は無視される |

変更を反映するには、サーバーを再起動してください。

## ビルド

JDK 17 以上と Maven が必要です。

```sh
mvn package
```

`target/FastUseUtils-<version>.jar` が生成されます。

### リリース

`pom.xml` の `version` を更新し、`v` を付けた同じ番号のタグ（例: `v7.3`）を push すると、GitHub Actions がビルドして Releases に登録します。

## ライセンス

[LGPL-3.0](LICENSE)
