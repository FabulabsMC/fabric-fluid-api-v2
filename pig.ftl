<#assign impl>net.fabricmc.fabric.impl</#assign>
<#assign implClient>net.fabricmc.fabric.mixin</#assign>
<#if packageName?starts_with(impl) || packageName?starts_with(implClient)>
    <#assign isImpl>true</#assign>
<#else>
    <#assign isImpl>false</#assign>
</#if>
${generated}
<#if isImpl?boolean>
	@ApiStatus.Internal
</#if>
@NullMarked
package ${packageName};

<#if isImpl?boolean>
	import org.jetbrains.annotations.ApiStatus;
</#if>
import org.jspecify.annotations.NullMarked;
