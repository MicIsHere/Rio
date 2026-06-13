# Rio

Rio is a small Syslog receiver that forwards selected firewall logs to PushDeer.

The project name comes from Rio, a character from the game Blue Archive. Character reference: https://schaledb.com/student/rio

It listens for Syslog messages over UDP or TCP, formats known firewall fields into a readable message, and sends the result through:

```text
https://api2.pushdeer.com/message/push?pushkey=<key>&text=<message>
```

## Requirements

- JDK 17 or newer
- A PushDeer push key

## Build

Build the executable fat jar:

```bash
./gradlew jar
```

The jar is generated at:

```text
build/libs/rio-0.0.1.jar
```

Runtime dependencies are included in the jar.

## Run

Run from Gradle:

```bash
./gradlew run --args="--pushkey <key>"
```

Run the packaged jar:

```bash
java -jar build/libs/rio-0.0.1.jar --pushkey <key>
```

By default the server listens on UDP port `5514`.

## Options

```text
--pushkey <key>              Required. PushDeer push key. Can also use PUSHDEER_PUSHKEY.
--protocol <udp|tcp>         Syslog transport. Default: udp.
--host <address>             Local bind address. Default: all interfaces.
--port <port>                Local syslog port. Default: 5514.
--max-message-size <bytes>   UDP receive buffer size. Default: 65535.
--log-type <types>           Comma-separated log type allowlist. Can also use FIREWALL_LOG_TYPES.
--connect-timeout-ms <ms>    PushDeer connect timeout. Default: 3000.
--request-timeout-ms <ms>    PushDeer request timeout. Default: 5000.
```

Example:

```bash
java -jar build/libs/rio-0.0.1.jar \
  --pushkey <key> \
  --port 5514 \
  --log-type FIREWALLATCK
```

## Environment Variables

```text
PUSHDEER_PUSHKEY
SYSLOG_PROTOCOL
SYSLOG_HOST
SYSLOG_PORT
SYSLOG_MAX_MESSAGE_SIZE
FIREWALL_LOG_TYPES
PUSHDEER_CONNECT_TIMEOUT_MS
PUSHDEER_REQUEST_TIMEOUT_MS
```

Example:

```bash
PUSHDEER_PUSHKEY=<key> FIREWALL_LOG_TYPES=FIREWALLATCK java -jar build/libs/rio-0.0.1.jar
```

## Log Filtering

If `--log-type` is not configured, all received logs are pushed.

If `--log-type` is configured, Rio only pushes logs whose type matches the allowlist. The type is read from:

- `Type=...`
- `LogType=...`
- Huawei-style Syslog header name, for example `FIREWALLATCK` from:

```text
10:46:18+08:00 Eudemon1000E-M %%01ATK/4/FIREWALLATCK(l)[41]
```

That header is formatted as:

```text
module: ATK
severity: 4
name: FIREWALLATCK
```

## Supported Firewall Fields

Rio formats these key-value fields when they are present:

```text
IPVer=                  -> ip-version
Protocol=               -> protocol
SourceIP=               -> source-ip
SourcePort=             -> source-port
DestinationIP=          -> destination-ip
DestinationPort=        -> destination-port
SourceNatIP=            -> source-nat-ip
SourceNatPort=          -> source-nat-port
DestinationNatIP=       -> destination-nat-ip
DestinationNatPort=     -> destination-nat-port
BeginTime=              -> begin-time
EndTime=                -> end-time
SendPkts=               -> send-packets
SendBytes=              -> send-bytes
RcvPkts=                -> receive-packets
RcvBytes=               -> receive-bytes
SourceVpnID=            -> source-vpn-ID
DestinationVpnID=       -> destination-vpn-ID
PolicyName=             -> security-policy
UserName=               -> user
UserGroup=              -> user-group
SourceZone=             -> source-zone
DestinationZone=        -> destination-zone
VsysName=               -> vsys
CloseReason=            -> close-reason
ApplicationName=        -> application
```

If no known fields or supported header are found, Rio pushes the original Syslog message.
