<template>
  <div class="home-container">
    <el-container>
      <!-- 顶部导航 -->
      <el-header>
        <div class="header-left">
          <h3>学生信息管理系统</h3>
        </div>
        <div class="header-right">
          <el-tag :type="role === 'ADMIN' ? 'danger' : 'success'" class="role-tag">
            {{ role === 'ADMIN' ? '超级用户' : '普通用户' }}
          </el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-icon><User /></el-icon>
              <span>{{ username }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="students">学生管理</el-dropdown-item>
                <el-dropdown-item command="switch-role" divided>
                  切换为 {{ role === 'ADMIN' ? '普通用户' : '超级用户' }}
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, ArrowDown } from '@element-plus/icons-vue'
import { authAPI } from '../api'

const router = useRouter()
const route = useRoute()

const username = ref(localStorage.getItem('username') || '')
const role = ref(localStorage.getItem('role') || 'USER')

onMounted(async () => {
  // 获取当前用户信息
  try {
    const res = await authAPI.getCurrentUser()
    username.value = res.data.username
    role.value = res.data.role
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})

const handleCommand = async (command) => {
  if (command === 'students') {
    router.push('/students')
  } else if (command === 'switch-role') {
    try {
      await ElMessageBox.confirm(
        `确定要切换为 ${role.value === 'ADMIN' ? '普通用户' : '超级用户'} 吗？`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      const targetRole = role.value === 'ADMIN' ? 'USER' : 'ADMIN'
      const res = await authAPI.switchRole({ targetRole })
      
      role.value = targetRole
      localStorage.setItem('role', targetRole)
      
      ElMessage.success(`已切换为 ${targetRole === 'ADMIN' ? '超级用户' : '普通用户'}`)
    } catch (error) {
      if (error !== 'cancel') {
        console.error('切换角色失败:', error)
      }
    }
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('role')
      
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (error) {
      // 用户取消
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
}

.el-container {
  min-height: 100vh;
}

.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #409eff;
  color: white;
  padding: 0 20px;
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.role-tag {
  font-size: 12px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  color: white;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: rgba(255, 255, 255, 0.2);
}

.el-main {
  padding: 20px;
}
</style>