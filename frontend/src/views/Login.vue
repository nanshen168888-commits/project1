<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>数字资产平台</h1>
        <p>后台管理系统</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
        <span>默认账号: admin2 / 888888</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'


const router = useRouter()

const userStore = useUserStore()

const formRef = ref()

const loading = ref(false)



const form = reactive({

  username:'',

  password:''

})



const rules = {

  username:[
    {
      required:true,
      message:'请输入用户名',
      trigger:'blur'
    }
  ],

  password:[
    {
      required:true,
      message:'请输入密码',
      trigger:'blur'
    }
  ]

}



const handleLogin = async()=>{


  if(!formRef.value) return



  await formRef.value.validate(async(valid)=>{


    if(!valid) return



    loading.value=true



    try{


      const result = await userStore.login(
          form.username,
          form.password
      )



      if(result.success){


        ElMessage.success('登录成功')



        // ✅ 修改这里
        router.push('/admin')



      }else{


        ElMessage.error(
            result.message || '登录失败'
        )


      }



    }catch(error){


      console.error(error)

      ElMessage.error(
          '登录失败，请重试'
      )


    }finally{


      loading.value=false


    }


  })


}

</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.login-header {
  text-align: center;
  margin-bottom: 30px;
}
.login-header h1 {
  font-size: 24px;
  margin: 0;
  color: #333;
}
.login-header p {
  color: #999;
  margin: 8px 0 0;
}
.login-footer {
  text-align: center;
  margin-top: 20px;
  color: #999;
  font-size: 12px;
}
</style>
