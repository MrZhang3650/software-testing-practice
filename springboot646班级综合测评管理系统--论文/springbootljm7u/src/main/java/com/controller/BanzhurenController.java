package com.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Map;
import java.util.Date;
import javax.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.annotation.IgnoreAuth;
import com.entity.BanzhurenEntity;
import com.entity.view.BanzhurenView;
import com.service.BanzhurenService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;

/**
 * 班主任
 * 后端接口
 * @author 
 * @email 
 * @date 2022-03-21 12:11:49
 */
@Tag(name = "banzhuren控制层", description = "banzhuren")
@RestController
@RequestMapping("/banzhuren")
public class BanzhurenController {
    @Autowired
    private BanzhurenService banzhurenService;


    
	@Autowired
	private TokenService tokenService;
	
	/**
	 * 登录
	 */
	@Operation(summary = "登录", description = "登录")
	@IgnoreAuth
	@RequestMapping(value = "/login")
	public R login(String username, String password, String captcha, HttpServletRequest request) {
		BanzhurenEntity user = banzhurenService.selectOne(new EntityWrapper<BanzhurenEntity>().eq("banzhurengonghao", username));
		if(user==null || !user.getMima().equals(password)) {
			return R.error("账号或密码不正确");
		}
		
		String token = tokenService.generateToken(user.getId(), username,"banzhuren",  "班主任" );
		return R.ok().put("token", token);
	}
	
	/**
     * 注册
     */
	@Operation(summary = "注册", description = "注册",parameters = {
			@Parameter(name = "banzhuren", description = "实体对象")
	})
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody BanzhurenEntity banzhuren){
    	//ValidatorUtils.validateEntity(banzhuren);
    	BanzhurenEntity user = banzhurenService.selectOne(new EntityWrapper<BanzhurenEntity>().eq("banzhurengonghao", banzhuren.getBanzhurengonghao()));
		if(user!=null) {
			return R.error("注册用户已存在");
		}
		Long uId = new Date().getTime();
		banzhuren.setId(uId);
        banzhurenService.insert(banzhuren);
        return R.ok();
    }

	
	/**
	 * 退出
	 */
	@Operation(summary = "退出", description = "退出")
	@RequestMapping("/logout")
	public R logout(HttpServletRequest request) {
		request.getSession().invalidate();
		return R.ok("退出成功");
	}
	
	/**
     * 获取用户的session用户信息
     */
	@Operation(summary = "获取用户的session用户信息", description = "获取用户的session用户信息")
    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request){
    	Long id = (Long)request.getSession().getAttribute("userId");
        BanzhurenEntity user = banzhurenService.selectById(id);
        return R.ok().put("data", user);
    }
    
    /**
     * 密码重置
     */
	@Operation(summary = "密码重置", description = "密码重置")
    @IgnoreAuth
	@RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request){
    	BanzhurenEntity user = banzhurenService.selectOne(new EntityWrapper<BanzhurenEntity>().eq("banzhurengonghao", username));
    	if(user==null) {
    		return R.error("账号不存在");
    	}
        user.setMima("123456");
        banzhurenService.updateById(user);
        return R.ok("密码已重置为：123456");
    }


    /**
     * 后端列表
     */
	@Operation(summary = "后端列表", description = "后端列表")
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,BanzhurenEntity banzhuren,
		HttpServletRequest request){
        EntityWrapper<BanzhurenEntity> ew = new EntityWrapper<BanzhurenEntity>();
		PageUtils page = banzhurenService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, banzhuren), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@Operation(summary = "前端列表", description = "前端列表")
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,BanzhurenEntity banzhuren, 
		HttpServletRequest request){
        EntityWrapper<BanzhurenEntity> ew = new EntityWrapper<BanzhurenEntity>();
		PageUtils page = banzhurenService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, banzhuren), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
	@Operation(summary = "列表", description = "列表")
    @RequestMapping("/lists")
    public R list( BanzhurenEntity banzhuren){
       	EntityWrapper<BanzhurenEntity> ew = new EntityWrapper<BanzhurenEntity>();
      	ew.allEq(MPUtil.allEQMapPre( banzhuren, "banzhuren")); 
        return R.ok().put("data", banzhurenService.selectListView(ew));
    }

	 /**
     * 查询
     */
	 @Operation(summary = "查询", description = "查询")
    @RequestMapping("/query")
    public R query(BanzhurenEntity banzhuren){
        EntityWrapper< BanzhurenEntity> ew = new EntityWrapper< BanzhurenEntity>();
 		ew.allEq(MPUtil.allEQMapPre( banzhuren, "banzhuren")); 
		BanzhurenView banzhurenView =  banzhurenService.selectView(ew);
		return R.ok("查询班主任成功").put("data", banzhurenView);
    }
	
    /**
     * 后端详情
     */
	@Operation(summary = "后端详情", description = "后端详情")
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        BanzhurenEntity banzhuren = banzhurenService.selectById(id);
        return R.ok().put("data", banzhuren);
    }

    /**
     * 前端详情
     */
	@Operation(summary = "前端详情", description = "前端详情")
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        BanzhurenEntity banzhuren = banzhurenService.selectById(id);
        return R.ok().put("data", banzhuren);
    }
    



    /**
     * 后端保存
     */
	@Operation(summary = "后端保存", description = "后端保存")
    @RequestMapping("/save")
    public R save(@RequestBody BanzhurenEntity banzhuren, HttpServletRequest request){
    	banzhuren.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(banzhuren);
    	BanzhurenEntity user = banzhurenService.selectOne(new EntityWrapper<BanzhurenEntity>().eq("banzhurengonghao", banzhuren.getBanzhurengonghao()));
		if(user!=null) {
			return R.error("用户已存在");
		}
		banzhuren.setId(new Date().getTime());
        banzhurenService.insert(banzhuren);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
	@Operation(summary = "前端保存", description = "前端保存")
    @RequestMapping("/add")
    public R add(@RequestBody BanzhurenEntity banzhuren, HttpServletRequest request){
    	banzhuren.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(banzhuren);
    	BanzhurenEntity user = banzhurenService.selectOne(new EntityWrapper<BanzhurenEntity>().eq("banzhurengonghao", banzhuren.getBanzhurengonghao()));
		if(user!=null) {
			return R.error("用户已存在");
		}
		banzhuren.setId(new Date().getTime());
        banzhurenService.insert(banzhuren);
        return R.ok();
    }

    /**
     * 修改
     */
	@Operation(summary = "修改", description = "修改")
    @RequestMapping("/update")
    public R update(@RequestBody BanzhurenEntity banzhuren, HttpServletRequest request){
        //ValidatorUtils.validateEntity(banzhuren);
        banzhurenService.updateById(banzhuren);//全部更新
        return R.ok();
    }
    

    /**
     * 删除
     */
	@Operation(summary = "删除", description = "删除",parameters = {@Parameter(name = "id", description = "主键ID")})
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        banzhurenService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 提醒接口
     */
	@Operation(summary = "提醒接口", description = "提醒接口",parameters ={
			@Parameter(name = "columnName", description = "字段名"),
			@Parameter(name = "type", description = "提醒类型（1:小于等于；2:大于等于）"),
			@Parameter(name = "remindstart", description = "开始时间"),
			@Parameter(name = "remindend", description = "结束时间")
	})
	@RequestMapping("/remind/{columnName}/{type}")
	public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request, 
						 @PathVariable("type") String type,@RequestParam Map<String, Object> map) {
		map.put("column", columnName);
		map.put("type", type);
		
		if(type.equals("2")) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Calendar c = Calendar.getInstance();
			Date remindStartDate = null;
			Date remindEndDate = null;
			if(map.get("remindstart")!=null) {
				Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
				c.setTime(new Date()); 
				c.add(Calendar.DAY_OF_MONTH,remindStart);
				remindStartDate = c.getTime();
				map.put("remindstart", sdf.format(remindStartDate));
			}
			if(map.get("remindend")!=null) {
				Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
				c.setTime(new Date());
				c.add(Calendar.DAY_OF_MONTH,remindEnd);
				remindEndDate = c.getTime();
				map.put("remindend", sdf.format(remindEndDate));
			}
		}
		
		Wrapper<BanzhurenEntity> wrapper = new EntityWrapper<BanzhurenEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}


		int count = banzhurenService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	







}
