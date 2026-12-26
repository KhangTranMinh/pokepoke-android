# libs-repo

Repo Maven dạng file cho thư viện không có trên registry (`settings.gradle.kts` chỉ tìm group `com.khangtm.pokepoke` ở đây). Commit cùng app nên CI / CD build được, không cần `mavenLocal` hay token.

## `com.khangtm.pokepoke:rewards:0.3.0`

Trang Compose Multiplatform của repo `pokepoke-crossplatform`, build từ commit `d5ecb69` (C03: kho quà, giỏ, đổi quà). Version khai báo ở `gradle/libs.versions.toml` (`rewards`).

Chỉ commit phần app Android cần: `.module` + `.pom` của `rewards` và `.aar` + `.module` + `.pom` của `rewards-android`. Không commit klib iOS, sources jar, jar metadata, checksum.

Cập nhật (đổi version ở repo cross-platform trước; publish đè cùng version thì Gradle có thể dùng bản cache):

```sh
# trong repo pokepoke-crossplatform
cd cmp
export JAVA_HOME=$(/usr/libexec/java_home -v 21) ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew :rewards:publishAllPublicationsToDirRepository

# trong repo app
SRC=<đường dẫn repo cross>/cmp/build/maven/com/khangtm/pokepoke
DST=libs-repo/com/khangtm/pokepoke
V=0.3.0
mkdir -p $DST/rewards/$V $DST/rewards-android/$V
cp $SRC/rewards/$V/rewards-$V.{module,pom} $DST/rewards/$V/
cp $SRC/rewards-android/$V/rewards-android-$V.{aar,module,pom} $DST/rewards-android/$V/
```

Rồi sửa commit nguồn ở trên và xóa thư mục version cũ.
