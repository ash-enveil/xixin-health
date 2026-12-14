const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  lintOnSave: false,
  devServer: {
    port: 8081,
    proxy: {
      // 体检机构图片等静态资源由tijianserver提供
      '/images': {
        target: 'http://localhost:8080'
      }
    }
  }
})
