/* CSRF token：表单由 Thymeleaf 自动注入，AJAX 写请求从这里读取 */
function myshopAjaxHeaders(extra) {
    var headers = $.extend({}, extra || {});
    var token = $('meta[name="_csrf"]').attr('content');
    var headerName = $('meta[name="_csrf_header"]').attr('content') || 'X-CSRF-TOKEN';
    if (token) {
        headers[headerName] = token;
    }
    return headers;
}

/*---LEFT BAR ACCORDION----*/
$(function() {
    $('#nav-accordion').dcAccordion({
        eventType: 'click',
        autoClose: true,
        saveState: true,
        disableLink: true,
        speed: 'slow',
        showCount: false,
        autoExpand: true,
//        cookie: 'dcjq-accordion-1',
        classExpand: 'dcjq-current-parent'
    });
});

var Script = function () {


//    sidebar dropdown menu auto scrolling

    jQuery('#sidebar .sub-menu > a').click(function () {
        var o = ($(this).offset());
        diff = 250 - o.top;
        if(diff>0)
            $("#sidebar").scrollTo("-="+Math.abs(diff),500);
        else
            $("#sidebar").scrollTo("+="+Math.abs(diff),500);
    });



//    sidebar toggle

    $(function() {
        function responsiveView() {
            var wSize = $(window).width();
            if (wSize <= 768) {
                $('#container').addClass('sidebar-closed');
                $('#sidebar > ul').hide();
            }

            if (wSize > 768) {
                $('#container').removeClass('sidebar-close');
                $('#sidebar > ul').show();
            }
        }
        $(window).on('load', responsiveView);
        $(window).on('resize', responsiveView);
    });

    $('.fa-bars').click(function () {
        if ($('#sidebar > ul').is(":visible") === true) {
            $('#main-content').css({
                'margin-left': '0px'
            });
            $('#sidebar').css({
                'margin-left': '-210px'
            });
            $('#sidebar > ul').hide();
            $("#container").addClass("sidebar-closed");
        } else {
            $('#main-content').css({
                'margin-left': '210px'
            });
            $('#sidebar > ul').show();
            $('#sidebar').css({
                'margin-left': '0'
            });
            $("#container").removeClass("sidebar-closed");
        }
    });

// custom scrollbar
    // 禁用 niceScroll：它会创建独立的滚动容器，导致主内容区分页与滚动位置异常

    // 主页面保留浏览器原生滚动条，避免每页 20 条时翻页按钮被挡在视口外

// widget tools

    jQuery('.panel .tools .fa-chevron-down').click(function () {
        var el = jQuery(this).parents(".panel").children(".panel-body");
        if (jQuery(this).hasClass("fa-chevron-down")) {
            jQuery(this).removeClass("fa-chevron-down").addClass("fa-chevron-up");
            el.slideUp(200);
        } else {
            jQuery(this).removeClass("fa-chevron-up").addClass("fa-chevron-down");
            el.slideDown(200);
        }
    });

    jQuery('.panel .tools .fa-times').click(function () {
        jQuery(this).parents(".panel").parent().remove();
    });


//    tool tips

    $('.tooltips').tooltip();

//    popovers

    $('.popovers').popover();



// custom bar chart

    if ($(".custom-bar-chart")) {
        $(".bar").each(function () {
            var i = $(this).find(".value").html();
            $(this).find(".value").html("");
            $(this).find(".value").animate({
                height: i
            }, 2000)
        })
    }


}();

/* 后台列表页的删除操作：以 POST + CSRF token 提交，避免用 GET 产生副作用 */
$(function () {
    $(document).on('click', 'a[href*="/delete"]', function (event) {
        if (event.which > 1 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }

        var $link = $(this);
        event.preventDefault();
        if ($link.attr('data-ajax-busy') === 'true') {
            return;
        }
        if (!window.confirm('确认删除该记录吗？')) {
            return;
        }

        $link.attr('data-ajax-busy', 'true');
        $.ajax({
            url: $link.attr('href'),
            type: 'POST',
            cache: false,
            headers: myshopAjaxHeaders({'X-Requested-With': 'XMLHttpRequest'})
        }).done(function () {
            if (window.myshopReloadAdminPage) {
                window.myshopReloadAdminPage();
            } else {
                window.location.reload();
            }
        }).fail(function (jqXHR) {
            if (jqXHR.status === 401) {
                window.location.assign('/admin/login');
                return;
            }
            if (jqXHR.status === 403) {
                window.location.assign('/error/403');
                return;
            }
            window.alert('删除失败，请重试');
            $link.removeAttr('data-ajax-busy');
        });
    });
});

/* 后台列表页的检索与分页：局部更新，同时维护地址栏、历史记录和滚动位置 */
$(function () {
    var currentRequest = null;
    var lastListUrl = window.location.href;

    function syncUrl(url, pushState) {
        lastListUrl = url;
        if (!window.history) {
            return;
        }
        if (pushState && window.history.pushState) {
            window.history.pushState({listUrl: url}, '', url);
        } else if (window.history.replaceState) {
            window.history.replaceState({listUrl: url}, '', url);
        }
    }

    function loadAdminPage(url, options) {
        options = options || {};
        if (currentRequest) {
            currentRequest.abort();
        }
        currentRequest = $.ajax({
            url: url,
            type: 'GET',
            cache: false,
            headers: {'X-Requested-With': 'XMLHttpRequest'}
        }).done(function (html, textStatus, jqXHR) {
            var finalUrl = (jqXHR && jqXHR.responseURL) ? jqXHR.responseURL : url;
            if (finalUrl.indexOf('/admin/login') >= 0) {
                window.location.assign('/admin/login');
                return;
            }
            var $newMain = $('<div>').html(html).find('#main-content').first();
            if (!$newMain.length) {
                window.location.assign(finalUrl);
                return;
            }
            $('#main-content').replaceWith($newMain);
            if (!options.fromPopState) {
                syncUrl(finalUrl, options.pushState === true);
            } else {
                lastListUrl = finalUrl;
            }
            window.scrollTo(0, 0);
        }).fail(function (jqXHR) {
            if (jqXHR.status === 0) {
                return;
            }
            if (jqXHR.status === 401) {
                window.location.assign('/admin/login');
                return;
            }
            if (jqXHR.status === 403) {
                window.location.assign('/error/403');
                return;
            }
            window.location.assign(url);
        }).always(function () {
            currentRequest = null;
        });
    }

    if (window.history && window.history.replaceState) {
        window.history.replaceState({listUrl: lastListUrl}, '', lastListUrl);
    }

    window.myshopReloadAdminPage = function () {
        loadAdminPage(lastListUrl);
    };

    $(window).on('popstate', function (event) {
        var state = event.originalEvent ? event.originalEvent.state : null;
        var url = (state && state.listUrl) ? state.listUrl : window.location.href;
        loadAdminPage(url, {fromPopState: true});
    });

    $(document).on('submit', '#main-content form[method="get"]', function (event) {
        var $form = $(this);
        var action = $form.attr('action') || window.location.pathname;
        if (!/\/admin(?:[?/]|$)/.test(action)) {
            return;
        }
        event.preventDefault();
        loadAdminPage(action + '?' + $form.serialize(), {pushState: true});
    });

    $(document).on('click', '#main-content a[href*="page="]', function (event) {
        if (event.which > 1 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }
        event.preventDefault();
        loadAdminPage($(this).attr('href'), {pushState: true});
    });
});