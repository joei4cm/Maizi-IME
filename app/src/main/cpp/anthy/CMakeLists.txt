# Bundled fcitx5-anthy (日语). Built as an in-tree MODULE like rime,
# statically linking anthy-unicode so the main APK has Japanese input
# without a second plugin package.
#
# Only add_subdirectory(src) + po + profile: the full fcitx5-anthy project()
# wants ECM, PkgConfig, and GNUInstallDirs that the Android app cmake does
# not provide.

get_filename_component(TAPFEET_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../../../../.." ABSOLUTE)
set(ANTHY_CPP_DIR "${TAPFEET_ROOT}/plugin/anthy/src/main/cpp")

set(PROJECT_VERSION "5.1.10")
set(REQUIRED_FCITX_VERSION "5.1.13")

# anthy has GCC pragmas that LLVM does not recognize.
add_compile_options("-Wno-unknown-warning-option")
set(BUILD_SHARED_LIBS OFF)
add_subdirectory("${ANTHY_CPP_DIR}/anthy-cmake" anthy-unicode-build)
unset(BUILD_SHARED_LIBS)
set_target_properties(anthy-unicode anthydic-unicode PROPERTIES
        POSITION_INDEPENDENT_CODE ON)

set(ANTHY_TARGET anthy-unicode)

find_package(Gettext REQUIRED)
if (NOT TARGET Fcitx5::Module::Clipboard)
    find_package(Fcitx5Module REQUIRED COMPONENTS Clipboard)
endif()

add_definitions(-DFCITX_GETTEXT_DOMAIN=\"fcitx5-anthy\" -D_GNU_SOURCE)
fcitx5_add_i18n_definition()

add_subdirectory("${ANTHY_CPP_DIR}/fcitx5-anthy/src" fcitx5-anthy-src)
add_subdirectory("${ANTHY_CPP_DIR}/fcitx5-anthy/po" fcitx5-anthy-po)
add_subdirectory("${ANTHY_CPP_DIR}/fcitx5-anthy/profile" fcitx5-anthy-profile)

install(FILES
        "${PREBUILT_DIR}/anthy-dict/anthy.dic"
        "${ANTHY_CPP_DIR}/anthy-unicode.conf"
        DESTINATION "${FCITX_INSTALL_DATADIR}/anthy"
        COMPONENT prebuilt-assets
        )
