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
                $('#container').addClass('sidebar-close');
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
    $("#sidebar").niceScroll({styler:"fb",cursorcolor:"#4ECDC4", cursorwidth: '3', cursorborderradius: '10px', background: '#404040', spacebarenabled:false, cursorborder: ''});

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

/* 后台列表页的删除操作：异步调用接口，保持地址栏不变，成功后刷新当前列表 */
$(function () {
    $(document).on('click', 'a[href*="/delete"]', function (event) {
        if (event.which > 1 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }

        var $link = $(this);
        if ($link.attr('data-ajax-busy') === 'true') {
            event.preventDefault();
            return;
        }

        event.preventDefault();
        if (!window.confirm('确认删除该记录吗？')) {
            return;
        }

        $link.attr('data-ajax-busy', 'true');
        $.ajax({
            url: $link.attr('href'),
            type: 'GET',
            cache: false,
            headers: {'X-Requested-With': 'XMLHttpRequest'}
        }).done(function () {
            if (window.myshopReloadAdminPage) {
                window.myshopReloadAdminPage();
            } else {
                window.location.reload();
            }
        }).fail(function () {
            window.alert('删除失败，请重试');
            $link.removeAttr('data-ajax-busy');
        });
    });
});

/* 后台列表页的检索与分页：局部更新，地址栏不变、不整页刷新 */
$(function () {
    var loading = false;

    function loadAdminPage(url) {
        if (loading) {
            return;
        }
        loading = true;
        $.ajax({
            url: url,
            type: 'GET',
            cache: false,
            headers: {'X-Requested-With': 'XMLHttpRequest'}
        }).done(function (html) {
            var $newMain = $('<div>').html(html).find('#main-content').first();
            if ($newMain.length) {
                $('#main-content').replaceWith($newMain);
            } else {
                window.location.href = url;
            }
        }).fail(function () {
            window.location.href = url;
        }).always(function () {
            loading = false;
        });
    }

    window.myshopReloadAdminPage = function () {
        loadAdminPage(window.location.href);
    };

    $(document).on('submit', '#main-content form[method="get"]', function (event) {
        var $form = $(this);
        var action = $form.attr('action') || window.location.pathname;
        if (!/\/admin(?:[?/]|$)/.test(action)) {
            return;
        }
        event.preventDefault();
        loadAdminPage(action + '?' + $form.serialize());
    });

    $(document).on('click', '#main-content a[href*="page="]', function (event) {
        if (event.which > 1 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }
        event.preventDefault();
        loadAdminPage($(this).attr('href'));
    });
});