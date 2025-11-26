#!/bin/bash

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Registry 설정
REGISTRY="namung" 
TAG="latest"

echo -e "${GREEN}=== ERP 마이크로서비스 Docker 이미지 빌드 및 푸시 ===${NC}\n"

# 함수: 이미지 빌드 및 푸시
build_and_push() {
    local service_name=$1
    local service_dir=$2
    local dockerfile=$3
    
    echo -e "${YELLOW}[${service_name}] 빌드 시작...${NC}"
    
    # 서비스 디렉토리로 이동
    cd ${service_dir}
    
    # Docker 이미지 빌드 (multi-platform 지원)
    echo "Docker 이미지 빌드..."
    docker buildx build --platform linux/amd64,linux/arm64 \
        -t ${REGISTRY}/${service_name}:${TAG} \
        -f ${dockerfile} \
        --push \
        .
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[${service_name}] ✅ 빌드 및 푸시 완료${NC}\n"
    else
        echo -e "${RED}[${service_name}] ❌ 빌드 실패${NC}\n"
        exit 1
    fi
    
    # 원래 디렉토리로 복귀
    cd - > /dev/null
}

# Docker Buildx 설정 확인
if ! docker buildx version &> /dev/null; then
    echo -e "${YELLOW}Docker Buildx 설정 중...${NC}"
    docker buildx create --use --name multiplatform-builder
    docker buildx inspect --bootstrap
fi

# 서비스별 빌드 및 푸시
# build_and_push "employee-service" "../employ-service" "../Docker-files/Dockerfile-employee"
build_and_push "approval-request-service" "../approval-request-service" "../Docker-files/Dockerfile-approval-request"
# build_and_push "approval-processing-service" "../approval-processing-service" "../Docker-files/Dockerfile-approval-processing"
# build_and_push "notification-service" "../notification-service" "../Docker-files/Dockerfile-notification"

echo -e "${GREEN}=== 모든 이미지 빌드 및 푸시 완료! ===${NC}"
echo -e "\n빌드된 이미지:"
echo "  - ${REGISTRY}/employee-service:${TAG}"
echo "  - ${REGISTRY}/approval-request-service:${TAG}"
echo "  - ${REGISTRY}/approval-processing-service:${TAG}"
echo "  - ${REGISTRY}/notification-service:${TAG}"

echo -e "\n${YELLOW}다음 단계:${NC}"
echo "1. k8s/*.yaml 파일의 image 필드를 위 이미지 경로로 수정"
echo "2. VM에서 kubectl apply -f k8s/"