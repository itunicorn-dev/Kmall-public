const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  publicPath: '/',
  devServer: {
    historyApiFallback: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8896',
        changeOrigin: true,
        pathRewrite: {
          '^/api': '/springboot2502'
        }
      }
    }
  }
})
