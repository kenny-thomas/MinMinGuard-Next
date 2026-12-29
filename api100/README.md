# API 100 compatibility declarations

The Java API sources are unmodified from libxposed/api commit
`a42f85d06eac3373d266a534ab3b31a584b30774` (2023-10-10, Apache-2.0).
The AIDL files in app/src/main/aidl come from libxposed/service at
`4351a73` (2023-10-10, Apache-2.0). These are the source generations used by
mywalkb/LSPosed_mod v1.9.3, whose framework reports API 100. Neither the modern
API nor the legacy API is packaged inside the app. The service AIDL client is
packaged so the manager UI can publish preferences using the framework binder.
