FROM eclipse-temurin:17-jdk
ENV ANDROID_HOME=/opt/android-sdk
RUN apt-get update && apt-get install -y unzip curl
RUN sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
WORKDIR /app