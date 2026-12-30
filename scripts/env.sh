#!/bin/bash
# 환경변수를 저장소 밖 ~/.harucourse/.env에 저장, 값은 화면과 명령 기록에 남지 않음
#   init           파일을 만들고 DB 비밀번호를 무작위로 생성, 이미 있으면 건드리지 않음
#   set 이름...    값 입력, 이미 있으면 교체
#   check          이름마다 값이 있는지만 표시, 값은 표시하지 않음
#   서버에서는 HARUCOURSE_ENV_FILE로 파일 위치 지정
set -euo pipefail

env_file="${HARUCOURSE_ENV_FILE:-$HOME/.harucourse/.env}"
example="$(cd "$(dirname "$0")/.." && pwd)/.env.example"
temporary=""
trap 'if [ -n "$temporary" ]; then rm -f "$temporary"; fi' EXIT
umask 077

require_file() {
    if [ ! -f "$env_file" ]; then
        echo "먼저 scripts/env.sh init 을 실행하세요." >&2
        exit 1
    fi
}

# 임시 파일에 다 쓴 뒤 한 번에 교체, 중간에 끊겨도 원래 파일 유지
save() {
    temporary="$(mktemp "$env_file.XXXXXX")"
    grep -v "^$1=" "$env_file" > "$temporary" || true

    # 마지막 줄이 줄바꿈 없이 끝나도 합쳐지지 않게 함
    if [ -s "$temporary" ] && [ -n "$(tail -c 1 "$temporary")" ]; then
        echo >> "$temporary"
    fi

    printf '%s=%s\n' "$1" "$2" >> "$temporary"
    mv "$temporary" "$env_file"
    temporary=""
}

init() {
    if [ -e "$env_file" ]; then
        echo "이미 있습니다: $env_file"
        return
    fi

    mkdir -p "$(dirname "$env_file")"
    printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 24)" > "$env_file"
    echo "만들었습니다: $env_file"
}

set_values() {
    require_file

    if [ "$#" -eq 0 ]; then
        echo "입력할 이름을 적으세요. 예: scripts/env.sh set MAP_API_KEY" >&2
        exit 1
    fi

    local name value
    for name in "$@"; do
        if ! [[ "$name" =~ ^[A-Z][A-Z0-9_]*$ ]]; then
            echo "이름은 영어 대문자, 숫자, 밑줄만 쓸 수 있습니다. 값은 이름 뒤에 적지 않습니다." >&2
            exit 1
        fi

        if [ -f "$example" ] && ! grep -q "^$name=" "$example"; then
            echo "$name: .env.example에 없는 이름입니다. 오타를 확인하거나 이름을 먼저 추가하세요." >&2
            exit 1
        fi
    done

    for name in "$@"; do
        read -rsp "$name 붙여넣기 (화면에 보이지 않음): " value || true
        echo
        value="$(printf '%s' "$value" | tr -d '\r')"

        # Docker Compose와 Spring이 서로 다르게 읽는 문자는 받지 않음
        case "$value" in
            "" | *[[:space:]]* | *[\"\'\\\$\#\`]*)
                echo "$name: 빈 값이거나 공백, 따옴표, \\, \$, #, \` 가 있어 저장하지 않았습니다." >&2
                exit 1
                ;;
        esac

        save "$name" "$value"
        echo "$name: 저장"
    done
    echo "서버를 다시 시작하면 적용됩니다."
}

check() {
    require_file

    local source="$env_file" missing=0 name
    if [ -f "$example" ]; then
        source="$example"
    fi

    while IFS= read -r name; do
        if grep -q "^$name=." "$env_file"; then
            echo "$name: 있음"
        else
            echo "$name: 없음"
            missing=1
        fi
    done < <(sed -n 's/^\([A-Z][A-Z0-9_]*\)=.*/\1/p' "$source")
    return "$missing"
}

case "${1:-}" in
    init) init ;;
    set) shift; set_values "$@" ;;
    check) check ;;
    *) sed -n '2,6s/^# *//p' "$0"; exit 1 ;;
esac
