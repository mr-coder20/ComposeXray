package compose.xray.scanner

import compose.xray.model.RiskLevel
import compose.xray.model.Technology

class TechnologyDetector {

    private data class Signature(
        val name: String,
        val category: String,
        val patterns: List<Regex>,
        val riskLevel: RiskLevel = RiskLevel.SAFE,
        val cve: String? = null,
        val description: String? = null
    )

    private val signatures = listOf(
        // =============================================
        // CMS & PLATFORMS
        // =============================================
        Signature("WordPress", "CMS", listOf(Regex("wp-content|wp-includes|generator\" content=\"WordPress", RegexOption.IGNORE_CASE))),
        Signature("Joomla", "CMS", listOf(Regex("generator\" content=\"Joomla|joomla-script", RegexOption.IGNORE_CASE))),
        Signature("Drupal", "CMS", listOf(Regex("Drupal\\.settings|Drupal\\.behaviors", RegexOption.IGNORE_CASE))),
        Signature("Ghost", "CMS", listOf(Regex("ghost-search|generator\" content=\"Ghost", RegexOption.IGNORE_CASE))),
        Signature("Wix", "Website Builder", listOf(Regex("wix\\.com|_wix_", RegexOption.IGNORE_CASE))),
        Signature("Shopify", "Ecommerce", listOf(Regex("cdn\\.shopify\\.com|Shopify\\.shop", RegexOption.IGNORE_CASE))),
        Signature("Squarespace", "Website Builder", listOf(Regex("squarespace\\.com|static1\\.squarespace\\.com", RegexOption.IGNORE_CASE))),
        Signature("Webflow", "Website Builder", listOf(Regex("data-wf-page"))),
        Signature("Magento", "Ecommerce", listOf(Regex("Mage\\.Cookies|varien/|magento", RegexOption.IGNORE_CASE))),
        Signature("PrestaShop", "Ecommerce", listOf(Regex("PrestaShop|prestashop", RegexOption.IGNORE_CASE))),
        Signature("BigCommerce", "Ecommerce", listOf(Regex("cdn11\\.bigcommerce\\.com|bc-app-container", RegexOption.IGNORE_CASE))),
        Signature("HubSpot", "CMS", listOf(Regex("hubspot\\.com|hs-script", RegexOption.IGNORE_CASE))),
        Signature("TYPO3", "CMS", listOf(Regex("TYPO3|typo3", RegexOption.IGNORE_CASE))),
        Signature("Umbraco", "CMS", listOf(Regex("umbraco|Umbraco", RegexOption.IGNORE_CASE))),
        Signature("Sitecore", "CMS", listOf(Regex("sitecore|Sitecore", RegexOption.IGNORE_CASE))),
        Signature("Django CMS", "CMS", listOf(Regex("django\\.cms|django-cms", RegexOption.IGNORE_CASE))),
        Signature("Laravel", "PHP Framework", listOf(Regex("laravel|Laravel", RegexOption.IGNORE_CASE))),
        Signature("Symfony", "PHP Framework", listOf(Regex("symfony|Symfony", RegexOption.IGNORE_CASE))),
        Signature("Craft CMS", "CMS", listOf(Regex("craftcms|Craft CMS", RegexOption.IGNORE_CASE))),
        Signature("Statamic", "CMS", listOf(Regex("Statamic|statamic", RegexOption.IGNORE_CASE))),
        Signature("October CMS", "CMS", listOf(Regex("OctoberCMS|octobercms", RegexOption.IGNORE_CASE))),
        Signature("Concrete CMS", "CMS", listOf(Regex("concrete5|concretecms", RegexOption.IGNORE_CASE))),
        Signature("DotNetNuke (DNN)", "CMS", listOf(Regex("DNN|DotNetNuke", RegexOption.IGNORE_CASE))),
        Signature("Kentico", "CMS", listOf(Regex("Kentico|kentico", RegexOption.IGNORE_CASE))),
        Signature("Plone", "CMS", listOf(Regex("Plone|plone", RegexOption.IGNORE_CASE))),
        Signature("Jekyll", "Static Site Generator", listOf(Regex("jekyll|Jekyll", RegexOption.IGNORE_CASE))),
        Signature("Hugo", "Static Site Generator", listOf(Regex("Hugo|hugo", RegexOption.IGNORE_CASE))),
        Signature("Gatsby", "Static Site Generator", listOf(Regex("gatsby|Gatsby", RegexOption.IGNORE_CASE))),
        Signature("Eleventy (11ty)", "Static Site Generator", listOf(Regex("11ty|eleventy", RegexOption.IGNORE_CASE))),

        // =============================================
        // WORDPRESS PLUGINS (DEEP FORENSIC)
        // =============================================
        Signature("WooCommerce", "Ecommerce Plugin", listOf(Regex("woocommerce|wc-settings|wc-cart-fragments", RegexOption.IGNORE_CASE))),
        Signature("Elementor", "Page Builder Plugin", listOf(Regex("elementor-widget|elementor-main-css|elementor-default-css", RegexOption.IGNORE_CASE))),
        Signature("WP Rocket", "Performance Plugin", listOf(Regex("wp-rocket|WP Rocket", RegexOption.IGNORE_CASE))),
        Signature("Slider Revolution", "Slider Plugin", listOf(Regex("revslider"), Regex("rs-plugin")), RiskLevel.CAUTION, "CVE-2020-35942", "Known for past directory traversal vulnerabilities."),
        Signature("TimThumb", "Legacy / Script", listOf(Regex("timthumb\\.php")), RiskLevel.DANGEROUS, "CVE-2011-4106", "Extreme risk. Deprecated script used for image resizing."),
        Signature("Contact Form 7", "Form Plugin", listOf(Regex("wpcf7-form", RegexOption.IGNORE_CASE))),
        Signature("RankMath SEO", "SEO Plugin", listOf(Regex("rank-math|Rank Math", RegexOption.IGNORE_CASE))),
        Signature("Yoast SEO", "SEO Plugin", listOf(Regex("Yoast SEO|yoast-schema", RegexOption.IGNORE_CASE))),
        Signature("Wordfence", "Security Plugin", listOf(Regex("wordfence", RegexOption.IGNORE_CASE))),
        Signature("Sucuri", "Security Plugin", listOf(Regex("sucuri", RegexOption.IGNORE_CASE))),
        Signature("All in One SEO", "SEO Plugin", listOf(Regex("aioseo", RegexOption.IGNORE_CASE))),
        Signature("Jetpack", "Multipurpose Plugin", listOf(Regex("jetpack-", RegexOption.IGNORE_CASE))),
        Signature("WPForms", "Form Plugin", listOf(Regex("wpforms-form", RegexOption.IGNORE_CASE))),
        Signature("Akismet", "Anti-Spam Plugin", listOf(Regex("akismet", RegexOption.IGNORE_CASE))),
        Signature("Divi", "Page Builder Plugin", listOf(Regex("divi-style|et-core-content", RegexOption.IGNORE_CASE))),
        Signature("Advanced Custom Fields (ACF)", "Plugin", listOf(Regex("advanced-custom-fields|acf-", RegexOption.IGNORE_CASE))),
        Signature("Gravity Forms", "Form Plugin", listOf(Regex("gravityforms|gform_", RegexOption.IGNORE_CASE))),
        Signature("Ninja Forms", "Form Plugin", listOf(Regex("ninja-forms|nf-", RegexOption.IGNORE_CASE))),
        Signature("WPBakery", "Page Builder", listOf(Regex("wpbakery|js_composer", RegexOption.IGNORE_CASE))),
        Signature("Beaver Builder", "Page Builder", listOf(Regex("fl-builder|beaver-builder", RegexOption.IGNORE_CASE))),
        Signature("The Events Calendar", "Calendar Plugin", listOf(Regex("tribe-events|the-events-calendar", RegexOption.IGNORE_CASE))),
        Signature("Smush", "Image Plugin", listOf(Regex("wp-smush|smush-", RegexOption.IGNORE_CASE))),
        Signature("WP Super Cache", "Cache Plugin", listOf(Regex("wp-super-cache|WPSuperCache", RegexOption.IGNORE_CASE))),
        Signature("W3 Total Cache", "Cache Plugin", listOf(Regex("w3-total-cache|W3TC", RegexOption.IGNORE_CASE))),
        Signature("LiteSpeed Cache", "Cache Plugin", listOf(Regex("litespeed-cache|LSCWP", RegexOption.IGNORE_CASE))),
        Signature("Autoptimize", "Performance Plugin", listOf(Regex("autoptimize|autoptimize-", RegexOption.IGNORE_CASE))),
        Signature("WPML", "Multilingual Plugin", listOf(Regex("wpml|WPML", RegexOption.IGNORE_CASE))),
        Signature("Polylang", "Multilingual Plugin", listOf(Regex("polylang|pll_", RegexOption.IGNORE_CASE))),
        Signature("MemberPress", "Membership Plugin", listOf(Regex("memberpress|MEPR_", RegexOption.IGNORE_CASE))),
        Signature("LearnDash", "LMS Plugin", listOf(Regex("learndash|sfwd-", RegexOption.IGNORE_CASE))),
        Signature("Tutor LMS", "LMS Plugin", listOf(Regex("tutor-lms|tutor-", RegexOption.IGNORE_CASE))),
        Signature("WP-PageNavi", "Navigation Plugin", listOf(Regex("wp-pagenavi|wp_pagenavi", RegexOption.IGNORE_CASE))),
        Signature("Redirection", "Plugin", listOf(Regex("redirection|redirection-", RegexOption.IGNORE_CASE))),
        Signature("Broken Link Checker", "Plugin", listOf(Regex("broken-link-checker|blc-", RegexOption.IGNORE_CASE))),
        Signature("Better Search Replace", "Plugin", listOf(Regex("better-search-replace|bsr-", RegexOption.IGNORE_CASE))),
        Signature("Really Simple SSL", "SSL Plugin", listOf(Regex("really-simple-ssl|rssl-", RegexOption.IGNORE_CASE))),
        Signature("UpdraftPlus", "Backup Plugin", listOf(Regex("updraftplus|updraft-", RegexOption.IGNORE_CASE))),
        Signature("BackupBuddy", "Backup Plugin", listOf(Regex("backupbuddy|pb_backupbuddy", RegexOption.IGNORE_CASE))),
        Signature("MainWP", "Management Plugin", listOf(Regex("mainwp|MainWP", RegexOption.IGNORE_CASE))),
        Signature("iThemes Security", "Security Plugin", listOf(Regex("ithemes-security|itsec_", RegexOption.IGNORE_CASE))),
        Signature("Solid Security", "Security Plugin", listOf(Regex("solid-security|solid_", RegexOption.IGNORE_CASE))),
        Signature("All-in-One WP Migration", "Migration Plugin", listOf(Regex("ai1wm|all-in-one-wp-migration", RegexOption.IGNORE_CASE))),
        Signature("WP Migrate DB", "Migration Plugin", listOf(Regex("wp-migrate-db|wpmdb-", RegexOption.IGNORE_CASE))),
        Signature("Smash Balloon", "Social Feed Plugin", listOf(Regex("smash-balloon|cff-|sby-|ctf-", RegexOption.IGNORE_CASE))),

        // =============================================
        // FIREWALLS & WAF
        // =============================================
        Signature("Cloudflare", "WAF / Security", listOf(Regex("cloudflare|cf-ray|__cfduid", RegexOption.IGNORE_CASE))),
        Signature("Akamai", "WAF / Security", listOf(Regex("akamai", RegexOption.IGNORE_CASE))),
        Signature("Imperva / Incapsula", "WAF / Security", listOf(Regex("imperva|incapsula|_incapsula_", RegexOption.IGNORE_CASE))),
        Signature("Cloudfront", "CDN / Delivery", listOf(Regex("cloudfront\\.net", RegexOption.IGNORE_CASE))),
        Signature("Netlify", "PaaS / Hosting", listOf(Regex("netlify", RegexOption.IGNORE_CASE))),
        Signature("Vercel", "PaaS / Hosting", listOf(Regex("vercel", RegexOption.IGNORE_CASE))),
        Signature("AWS Shield", "WAF / Security", listOf(Regex("awsshield|AWSShield", RegexOption.IGNORE_CASE))),
        Signature("Azure Front Door", "CDN / WAF", listOf(Regex("azurefd\\.net|Azure-FD", RegexOption.IGNORE_CASE))),
        Signature("Fastly", "CDN", listOf(Regex("fastly", RegexOption.IGNORE_CASE))),
        Signature("StackPath", "CDN / WAF", listOf(Regex("stackpath", RegexOption.IGNORE_CASE))),
        Signature("KeyCDN", "CDN", listOf(Regex("keycdn", RegexOption.IGNORE_CASE))),
        Signature("Bunny CDN", "CDN", listOf(Regex("bunnycdn|b-cdn\\.net", RegexOption.IGNORE_CASE))),
        Signature("CacheFly", "CDN", listOf(Regex("cachefly", RegexOption.IGNORE_CASE))),
        Signature("Sucuri Firewall", "WAF / Security", listOf(Regex("sucuri|cloudproxy\\.sucuri", RegexOption.IGNORE_CASE))),
        Signature("ModSecurity", "WAF", listOf(Regex("mod_security|ModSecurity", RegexOption.IGNORE_CASE))),

        // =============================================
        // WEB SERVERS
        // =============================================
        Signature("Nginx", "Web Server", listOf(Regex("nginx", RegexOption.IGNORE_CASE))),
        Signature("Apache", "Web Server", listOf(Regex("Apache", RegexOption.IGNORE_CASE))),
        Signature("LiteSpeed", "Web Server", listOf(Regex("LiteSpeed", RegexOption.IGNORE_CASE))),
        Signature("OpenResty", "Web Server", listOf(Regex("openresty", RegexOption.IGNORE_CASE))),
        Signature("IIS", "Web Server", listOf(Regex("Microsoft-IIS|IIS\\.", RegexOption.IGNORE_CASE))),
        Signature("Caddy", "Web Server", listOf(Regex("Caddy|caddy", RegexOption.IGNORE_CASE))),
        Signature("Tomcat", "Web Server / Servlet", listOf(Regex("Apache-Tomcat|Tomcat", RegexOption.IGNORE_CASE))),
        Signature("Jetty", "Web Server / Servlet", listOf(Regex("Jetty|jetty", RegexOption.IGNORE_CASE))),
        Signature("WildFly", "Web Server / Servlet", listOf(Regex("WildFly|wildfly", RegexOption.IGNORE_CASE))),
        Signature("Node.js (built-in)", "Web Server", listOf(Regex("Node\\.js|nodejs", RegexOption.IGNORE_CASE))),
        Signature("Express", "Web Framework", listOf(Regex("express|Express", RegexOption.IGNORE_CASE))),
        Signature("Kestrel", "Web Server", listOf(Regex("Kestrel|kestrel", RegexOption.IGNORE_CASE))),
        Signature("Gunicorn", "WSGI Server", listOf(Regex("gunicorn|Gunicorn", RegexOption.IGNORE_CASE))),
        Signature("uWSGI", "WSGI Server", listOf(Regex("uwsgi|uWSGI", RegexOption.IGNORE_CASE))),
        Signature("Traefik", "Reverse Proxy", listOf(Regex("traefik|Traefik", RegexOption.IGNORE_CASE))),
        Signature("HAProxy", "Reverse Proxy", listOf(Regex("haproxy|HAProxy", RegexOption.IGNORE_CASE))),
        Signature("Envoy", "Reverse Proxy", listOf(Regex("envoy|Envoy", RegexOption.IGNORE_CASE))),

        // =============================================
        // FRONTEND FRAMEWORKS
        // =============================================
        Signature("React", "Frontend Framework", listOf(Regex("_reactRootContainer|data-reactroot|react\\.development\\.js|react\\.production\\.min\\.js|createRoot|hydrateRoot", RegexOption.IGNORE_CASE))),
        Signature("Vue.js", "Frontend Framework", listOf(Regex("vue\\.js|vue\\.runtime\\.js|data-v-|__VUE__", RegexOption.IGNORE_CASE))),
        Signature("Angular", "Frontend Framework", listOf(Regex("ng-version|ng-app|ng-controller|ng_|angular\\.js|angular\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("Svelte", "Frontend Framework", listOf(Regex("svelte-|__svelte|svelte\\.js", RegexOption.IGNORE_CASE))),
        Signature("Next.js", "Frontend Framework", listOf(Regex("_next/static|next/data|__NEXT_DATA__|next\\.js", RegexOption.IGNORE_CASE))),
        Signature("Nuxt.js", "Frontend Framework", listOf(Regex("__NUXT__|nuxt\\.js|_nuxt/static", RegexOption.IGNORE_CASE))),
        Signature("SolidJS", "Frontend Framework", listOf(Regex("solid-js|solid\\.js", RegexOption.IGNORE_CASE))),
        Signature("Alpine.js", "Frontend Framework", listOf(Regex("alpine\\.js|x-data=|x-init=", RegexOption.IGNORE_CASE))),
        Signature("Preact", "Frontend Framework", listOf(Regex("preact\\.js|preact\\.min\\.js|preact\\.module", RegexOption.IGNORE_CASE))),
        Signature("Lit", "Frontend Framework", listOf(Regex("lit-html|lit-element|@lit/reactive-element", RegexOption.IGNORE_CASE))),
        Signature("Stencil", "Frontend Framework", listOf(Regex("stencil|Stencil", RegexOption.IGNORE_CASE))),
        Signature("Ember.js", "Frontend Framework", listOf(Regex("ember\\.js|Ember|ember-", RegexOption.IGNORE_CASE))),
        Signature("Backbone.js", "Frontend Framework", listOf(Regex("backbone\\.js|Backbone", RegexOption.IGNORE_CASE))),
        Signature("Mithril", "Frontend Framework", listOf(Regex("mithril|Mithril", RegexOption.IGNORE_CASE))),
        Signature("Marko", "Frontend Framework", listOf(Regex("marko\\.js|Marko", RegexOption.IGNORE_CASE))),
        Signature("Qwik", "Frontend Framework", listOf(Regex("qwik|Qwik", RegexOption.IGNORE_CASE))),
        Signature("SvelteKit", "Frontend Framework", listOf(Regex("sveltekit|__sveltekit", RegexOption.IGNORE_CASE))),
        Signature("Remix", "Frontend Framework", listOf(Regex("remix-run|remix\\.run", RegexOption.IGNORE_CASE))),
        Signature("Qwik", "Frontend Framework", listOf(Regex("qwik|qc-id|q:base", RegexOption.IGNORE_CASE))),
        Signature("Astro", "Frontend Framework", listOf(Regex("astro-root|astro-island", RegexOption.IGNORE_CASE))),
        Signature("SolidStart", "Frontend Framework", listOf(Regex("solid-start|solidstart", RegexOption.IGNORE_CASE))),
        Signature("Cloudflare Pages", "Cloud", listOf(Regex("pages\\.dev|cfpages", RegexOption.IGNORE_CASE))),
        Signature("Vercel", "Cloud", listOf(Regex("vercel\\.app|vercel-id", RegexOption.IGNORE_CASE))),
        Signature("Netlify", "Cloud", listOf(Regex("netlify\\.app|nf-request-id", RegexOption.IGNORE_CASE))),
        Signature("Supabase", "BaaS", listOf(Regex("supabase-js|supabase\\.co", RegexOption.IGNORE_CASE))),
        Signature("PocketBase", "BaaS", listOf(Regex("pocketbase", RegexOption.IGNORE_CASE))),
        Signature("Appwrite", "BaaS", listOf(Regex("appwrite", RegexOption.IGNORE_CASE))),

        // =============================================
        // JAVASCRIPT LIBRARIES
        // =============================================
        Signature("jQuery", "JavaScript Library", listOf(Regex("jquery\\.min\\.js|jquery\\.js|jQuery", RegexOption.IGNORE_CASE))),
        Signature("GSAP", "Animation Library", listOf(Regex("gsap\\.min\\.js|TweenMax|TimelineMax", RegexOption.IGNORE_CASE))),
        Signature("Three.js", "3D Library", listOf(Regex("three\\.min\\.js|three\\.js|THREE\\.", RegexOption.IGNORE_CASE))),
        Signature("Chart.js", "Chart Library", listOf(Regex("chart\\.js|Chart\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("D3.js", "Data Viz Library", listOf(Regex("d3\\.min\\.js|d3\\.js|d3_", RegexOption.IGNORE_CASE))),
        Signature("Lodash", "JS Utility", listOf(Regex("lodash\\.min\\.js|lodash\\.js|_\\s*\\.is", RegexOption.IGNORE_CASE))),
        Signature("Moment.js", "Date Library", listOf(Regex("moment\\.min\\.js|moment\\.js", RegexOption.IGNORE_CASE))),
        Signature("Axios", "HTTP Client", listOf(Regex("axios\\.min\\.js|axios\\.js", RegexOption.IGNORE_CASE))),
        Signature("HTMX", "JS Library", listOf(Regex("htmx\\.org|htmx\\.min\\.js|hx-", RegexOption.IGNORE_CASE))),
        Signature("Underscore.js", "JS Utility", listOf(Regex("underscore\\.min\\.js|underscore\\.js", RegexOption.IGNORE_CASE))),
        Signature("Algolia", "Search Library", listOf(Regex("algolia\\.net|algoliasearch|instantsearch", RegexOption.IGNORE_CASE))),
        Signature("Fuse.js", "Search Library", listOf(Regex("fuse\\.min\\.js|fuse\\.js", RegexOption.IGNORE_CASE))),
        Signature("Swiper", "Slider Library", listOf(Regex("swiper\\.min\\.js|swiper-bundle", RegexOption.IGNORE_CASE))),
        Signature("Fancybox", "Lightbox Library", listOf(Regex("fancybox|fancyapps", RegexOption.IGNORE_CASE))),
        Signature("Lightbox2", "Lightbox Library", listOf(Regex("lightbox\\.min\\.js|lightbox\\.js", RegexOption.IGNORE_CASE))),
        Signature("Masonry", "Layout Library", listOf(Regex("masonry\\.pkgd|masonry\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("Isotope", "Layout Library", listOf(Regex("isotope\\.pkgd|isotope\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("Select2", "UI Library", listOf(Regex("select2\\.min\\.js|select2\\.js", RegexOption.IGNORE_CASE))),
        Signature("Flatpickr", "Datepicker Library", listOf(Regex("flatpickr\\.min\\.js|flatpickr\\.js", RegexOption.IGNORE_CASE))),
        Signature("Datepicker (bootstrap)", "Datepicker Library", listOf(Regex("bootstrap-datepicker|datepicker\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("Prism.js", "Syntax Highlighting", listOf(Regex("prism\\.min\\.js|prism\\.js", RegexOption.IGNORE_CASE))),
        Signature("Highlight.js", "Syntax Highlighting", listOf(Regex("highlight\\.min\\.js|highlight\\.js|hljs\\.", RegexOption.IGNORE_CASE))),
        Signature("MathJax", "Math Rendering", listOf(Regex("MathJax|mathjax", RegexOption.IGNORE_CASE))),
        Signature("Katex", "Math Rendering", listOf(Regex("katex\\.min\\.js|katex\\.css", RegexOption.IGNORE_CASE))),
        Signature("PDF.js", "PDF Viewer", listOf(Regex("pdf\\.min\\.js|pdf\\.js", RegexOption.IGNORE_CASE))),
        Signature("Socket.IO", "WebSocket Library", listOf(Regex("socket\\.io\\.min\\.js|socket\\.io\\.js", RegexOption.IGNORE_CASE))),
        Signature("Pusher", "WebSocket Library", listOf(Regex("pusher\\.com|pusher\\.min\\.js", RegexOption.IGNORE_CASE))),
        Signature("Monaco Editor", "Code Editor", listOf(Regex("monaco-editor|vs/loader", RegexOption.IGNORE_CASE))),
        Signature("CodeMirror", "Code Editor", listOf(Regex("codemirror\\.min\\.js|codemirror\\.js", RegexOption.IGNORE_CASE))),
        Signature("Ace Editor", "Code Editor", listOf(Regex("ace\\.js|ace-min", RegexOption.IGNORE_CASE))),
        Signature("TinyMCE", "Rich Text Editor", listOf(Regex("tinymce\\.min\\.js|tinymce\\.js", RegexOption.IGNORE_CASE))),
        Signature("CKEditor", "Rich Text Editor", listOf(Regex("ckeditor\\.js|ckeditor5|CKEDITOR", RegexOption.IGNORE_CASE))),
        Signature("Quill", "Rich Text Editor", listOf(Regex("quill\\.min\\.js|quill\\.js", RegexOption.IGNORE_CASE))),
        Signature("Froala", "Rich Text Editor", listOf(Regex("froala_editor\\.min\\.js|froala\\.js", RegexOption.IGNORE_CASE))),
        Signature("Summernote", "Rich Text Editor", listOf(Regex("summernote|summernote-", RegexOption.IGNORE_CASE))),

        // =============================================
        // UI LIBRARIES & CSS FRAMEWORKS
        // =============================================
        Signature("Tailwind CSS", "UI Framework", listOf(Regex("tailwind\\.min\\.css|tailwindcss|@tailwind", RegexOption.IGNORE_CASE))),
        Signature("Bootstrap", "UI Framework", listOf(Regex("bootstrap\\.min\\.css|bootstrap\\.css|col-md-|col-lg-|bootstrap-", RegexOption.IGNORE_CASE))),
        Signature("Bootstrap 5", "UI Framework", listOf(Regex("bootstrap5|bs5-", RegexOption.IGNORE_CASE))),
        Signature("Material UI (MUI)", "UI Library", listOf(Regex("MuiButton|MuiContainer|mui-", RegexOption.IGNORE_CASE))),
        Signature("Chakra UI", "UI Library", listOf(Regex("chakra-ui|chakra\\.", RegexOption.IGNORE_CASE))),
        Signature("Font Awesome", "Icon Library", listOf(Regex("font-awesome|fontawesome|fa-\"|fa- ", RegexOption.IGNORE_CASE))),
        Signature("Bulma", "UI Framework", listOf(Regex("bulma\\.min\\.css|bulma\\.css", RegexOption.IGNORE_CASE))),
        Signature("Foundation", "UI Framework", listOf(Regex("foundation\\.min\\.css|foundation\\.css", RegexOption.IGNORE_CASE))),
        Signature("Semantic UI", "UI Framework", listOf(Regex("semantic\\.min\\.css|semantic\\.css|semantic-ui", RegexOption.IGNORE_CASE))),
        Signature("Materialize", "UI Framework", listOf(Regex("materialize\\.min\\.css|materialize\\.css", RegexOption.IGNORE_CASE))),
        Signature("UIKit", "UI Framework", listOf(Regex("uikit\\.min\\.css|uikit\\.css", RegexOption.IGNORE_CASE))),
        Signature("PureCSS", "UI Framework", listOf(Regex("pure\\.min\\.css|purecss", RegexOption.IGNORE_CASE))),
        Signature("Spectre CSS", "UI Framework", listOf(Regex("spectre\\.min\\.css|spectre\\.css", RegexOption.IGNORE_CASE))),
        Signature("Picocss", "UI Framework", listOf(Regex("picocss|@picocss", RegexOption.IGNORE_CASE))),
        Signature("Material Design Lite", "UI Framework", listOf(Regex("material\\.min\\.css|mdl-js", RegexOption.IGNORE_CASE))),
        Signature("Ant Design", "UI Library", listOf(Regex("antd|ant-design|anticon", RegexOption.IGNORE_CASE))),
        Signature("PrimeFaces / PrimeReact", "UI Library", listOf(Regex("primefaces|primereact|primeui", RegexOption.IGNORE_CASE))),
        Signature("Ionicons", "Icon Library", listOf(Regex("ionicons|ion-\"|ion-", RegexOption.IGNORE_CASE))),
        Signature("Material Icons", "Icon Library", listOf(Regex("Material+Icons|material-icons|iconMaterial", RegexOption.IGNORE_CASE))),
        Signature("Bootstrap Icons", "Icon Library", listOf(Regex("bootstrap-icons|bi-", RegexOption.IGNORE_CASE))),
        Signature("Tabler Icons", "Icon Library", listOf(Regex("tabler-icons|ti-", RegexOption.IGNORE_CASE))),
        Signature("Heroicons", "Icon Library", listOf(Regex("heroicons|heroicon-", RegexOption.IGNORE_CASE))),

        // =============================================
        // MISC / INFRASTRUCTURE
        // =============================================
        Signature("PHP", "Programming Language", listOf(Regex("\\.php|X-Powered-By: PHP", RegexOption.IGNORE_CASE)), RiskLevel.LEGACY),
        Signature("ASP.NET", "Programming Language", listOf(Regex("__VIEWSTATE|ASP\\.NET|__EVENTVALIDATION|__VIEWSTATEGENERATOR", RegexOption.IGNORE_CASE))),
        Signature("Java", "Programming Language", listOf(Regex("Java|java\\.", RegexOption.IGNORE_CASE))),
        Signature("Ruby on Rails", "Programming Language / Framework", listOf(Regex("rails|Ruby on Rails|ruby", RegexOption.IGNORE_CASE))),
        Signature("Python / Django", "Programming Language / Framework", listOf(Regex("django|Python|wsgi\\.py", RegexOption.IGNORE_CASE))),
        Signature("Flask", "Framework", listOf(Regex("flask|Flask", RegexOption.IGNORE_CASE))),
        Signature("FastAPI", "Framework", listOf(Regex("fastapi|FastAPI", RegexOption.IGNORE_CASE))),
        Signature("Spring Boot", "Framework", listOf(Regex("spring-boot|SpringBoot", RegexOption.IGNORE_CASE))),
        Signature("Go / Gin", "Programming Language", listOf(Regex("Golang|golang|gin\\.", RegexOption.IGNORE_CASE))),
        Signature("MySQL", "Database", listOf(Regex("mysql", RegexOption.IGNORE_CASE))),
        Signature("PostgreSQL", "Database", listOf(Regex("postgresql|postgres", RegexOption.IGNORE_CASE))),
        Signature("MongoDB", "Database", listOf(Regex("mongodb", RegexOption.IGNORE_CASE))),
        Signature("SQLite", "Database", listOf(Regex("sqlite|SQLite", RegexOption.IGNORE_CASE))),
        Signature("MariaDB", "Database", listOf(Regex("mariadb|MariaDB", RegexOption.IGNORE_CASE))),
        Signature("Redis", "Cache / Database", listOf(Regex("redis|Redis", RegexOption.IGNORE_CASE))),
        Signature("Memcached", "Cache", listOf(Regex("memcached|Memcached", RegexOption.IGNORE_CASE))),
        Signature("Elasticsearch", "Search / Database", listOf(Regex("elasticsearch|Elasticsearch|elastic-", RegexOption.IGNORE_CASE))),
        Signature("PWA", "Web Feature", listOf(Regex("manifest\\.json|service-worker\\.js", RegexOption.IGNORE_CASE))),
        Signature("Open Graph", "Social Metadata", listOf(Regex("og:title|og:type|og:url|og:image|og:description", RegexOption.IGNORE_CASE))),
        Signature("Twitter Cards", "Social Metadata", listOf(Regex("twitter:card|twitter:site|twitter:creator", RegexOption.IGNORE_CASE))),
        Signature("Schema.org", "Structured Data", listOf(Regex("schema\\.org|ld\\+json|application/ld\\+json", RegexOption.IGNORE_CASE))),
        Signature("Google Analytics (GA4)", "Analytics", listOf(Regex("google-analytics\\.com|googletagmanager\\.com|gtag\\(|GA4_|_ga\\b", RegexOption.IGNORE_CASE))),
        Signature("Google Analytics (UA)", "Analytics (Legacy)", listOf(Regex("analytics\\.js|ga\\(|ga\\.js", RegexOption.IGNORE_CASE))),
        Signature("Google Tag Manager", "Analytics", listOf(Regex("googletagmanager\\.com/gtm\\.js", RegexOption.IGNORE_CASE))),
        Signature("Hotjar", "Analytics", listOf(Regex("static\\.hotjar\\.com|hotjar-", RegexOption.IGNORE_CASE))),
        Signature("Mixpanel", "Analytics", listOf(Regex("mixpanel\\.com|mixpanel-js", RegexOption.IGNORE_CASE))),
        Signature("Amplitude", "Analytics", listOf(Regex("amplitude\\.com|analytics\\.amplitude", RegexOption.IGNORE_CASE))),
        Signature("Segment", "Analytics", listOf(Regex("segment\\.com/analytics|analytics\\.js", RegexOption.IGNORE_CASE))),
        Signature("Heap Analytics", "Analytics", listOf(Regex("heapanalytics\\.com|heap-\\.js", RegexOption.IGNORE_CASE))),
        Signature("FullStory", "Analytics", listOf(Regex("fullstory\\.com|fullstory-", RegexOption.IGNORE_CASE))),
        Signature("Matomo (Piwik)", "Analytics", listOf(Regex("matomo\\.js|piwik\\.js|matomo\\.org", RegexOption.IGNORE_CASE))),
        Signature("Clarity (Microsoft)", "Analytics", listOf(Regex("clarity\\.ms|clarity-", RegexOption.IGNORE_CASE))),
        Signature("Facebook Pixel", "Marketing", listOf(Regex("connect\\.facebook\\.net/en_US/fbevents\\.js|fbq\\(", RegexOption.IGNORE_CASE))),
        Signature("LinkedIn Insight Tag", "Marketing", listOf(Regex("linkedin\\.com/trk|insight-tag", RegexOption.IGNORE_CASE))),
        Signature("Twitter Pixel", "Marketing", listOf(Regex("static\\.ads-twitter\\.com/uwt\\.js", RegexOption.IGNORE_CASE))),
        Signature("Pinterest Tag", "Marketing", listOf(Regex("pinterest\\.com/ct/core\\.js|pintrk", RegexOption.IGNORE_CASE))),
        Signature("TikTok Pixel", "Marketing", listOf(Regex("tiktok\\.com/analytics|ttq-", RegexOption.IGNORE_CASE))),
        Signature("Reddit Pixel", "Marketing", listOf(Regex("reddit\\.com/static/pixel|rdt\\.", RegexOption.IGNORE_CASE))),
        Signature("Snapchat Pixel", "Marketing", listOf(Regex("snapchat\\.com/ads|snap-", RegexOption.IGNORE_CASE))),
        Signature("Supabase", "BaaS", listOf(Regex("supabase\\.co|supabase-js", RegexOption.IGNORE_CASE))),
        Signature("Firebase", "BaaS", listOf(Regex("firebase\\.google\\.com|firebasejs|firebase-", RegexOption.IGNORE_CASE))),
        Signature("PocketBase", "BaaS", listOf(Regex("pocketbase", RegexOption.IGNORE_CASE))),
        Signature("Appwrite", "BaaS", listOf(Regex("appwrite", RegexOption.IGNORE_CASE))),
        Signature("Parse", "BaaS", listOf(Regex("parseplatform|parse\\.js", RegexOption.IGNORE_CASE))),

        // =============================================
        // E-COMMERCE & PAYMENT
        // =============================================
        Signature("Stripe", "Payment Gateway", listOf(Regex("js\\.stripe\\.com|stripe-checkbox|stripe-", RegexOption.IGNORE_CASE))),
        Signature("PayPal", "Payment Gateway", listOf(Regex("paypal\\.com/sdk/js|www\\.paypalobjects\\.com|paypal-button", RegexOption.IGNORE_CASE))),
        Signature("Adyen", "Payment Gateway", listOf(Regex("adyen\\.com|adyen-", RegexOption.IGNORE_CASE))),
        Signature("Square", "Payment Gateway", listOf(Regex("square\\.com/checkout|square-", RegexOption.IGNORE_CASE))),
        Signature("Braintree", "Payment Gateway", listOf(Regex("braintree|braintree-", RegexOption.IGNORE_CASE))),
        Signature("Authorize.Net", "Payment Gateway", listOf(Regex("authorizenet\\.com|authorize\\.net", RegexOption.IGNORE_CASE))),
        Signature("2Checkout (Verifone)", "Payment Gateway", listOf(Regex("2checkout|verifone", RegexOption.IGNORE_CASE))),
        Signature("Mollie", "Payment Gateway", listOf(Regex("mollie\\.com|mollie-", RegexOption.IGNORE_CASE))),
        Signature("Razorpay", "Payment Gateway", listOf(Regex("razorpay\\.com|razorpay-", RegexOption.IGNORE_CASE))),
        Signature("PayU", "Payment Gateway", listOf(Regex("payu\\.|payu-", RegexOption.IGNORE_CASE))),

        // =============================================
        // AD NETWORKS & TRACKING
        // =============================================
        Signature("Google Ads", "Advertising", listOf(Regex("googlesyndication\\.com|adservice\\.google|doubleclick\\.net", RegexOption.IGNORE_CASE))),
        Signature("Taboola", "Advertising", listOf(Regex("taboola\\.com|taboola-", RegexOption.IGNORE_CASE))),
        Signature("Outbrain", "Advertising", listOf(Regex("outbrain\\.com|outbrain-", RegexOption.IGNORE_CASE))),
        Signature("Amazon Ads", "Advertising", listOf(Regex("amazon-adsystem\\.com|amzn_assoc", RegexOption.IGNORE_CASE))),
        Signature("Criteo", "Advertising", listOf(Regex("criteo\\.net|criteo-", RegexOption.IGNORE_CASE))),
        Signature("Media.net", "Advertising", listOf(Regex("media\\.net|media\\.com/ads", RegexOption.IGNORE_CASE))),
        Signature("AdRoll", "Advertising", listOf(Regex("adroll\\.com|adroll-", RegexOption.IGNORE_CASE))),
        Signature("The Trade Desk", "Advertising", listOf(Regex("thetradedesk\\.com|ttd-", RegexOption.IGNORE_CASE))),
        Signature("Index Exchange", "Advertising", listOf(Regex("indexww\\.com|indexexchange", RegexOption.IGNORE_CASE))),

        // =============================================
        // CHAT WIDGETS & LIVE CHAT
        // =============================================
        Signature("Intercom", "Chat Widget", listOf(Regex("intercomcdn\\.com|intercom\\.io|intercom-", RegexOption.IGNORE_CASE))),
        Signature("Zendesk Chat", "Chat Widget", listOf(Regex("zdassets\\.com|zendesk\\.com|zopim", RegexOption.IGNORE_CASE))),
        Signature("Tawk.to", "Chat Widget", listOf(Regex("tawk\\.to|tawk-", RegexOption.IGNORE_CASE))),
        Signature("LiveChat", "Chat Widget", listOf(Regex("livechatinc\\.com|livechat-", RegexOption.IGNORE_CASE))),
        Signature("Drift", "Chat Widget", listOf(Regex("drift\\.com|drift-js", RegexOption.IGNORE_CASE))),
        Signature("HubSpot Chat", "Chat Widget", listOf(Regex("hs-script|hubspot\\.com/chat", RegexOption.IGNORE_CASE))),
        Signature("Olark", "Chat Widget", listOf(Regex("olark\\.com|olark-", RegexOption.IGNORE_CASE))),
        Signature("Freshchat", "Chat Widget", listOf(Regex("freshchat\\.com|freshchat-", RegexOption.IGNORE_CASE))),
        Signature("Crisp", "Chat Widget", listOf(Regex("crisp\\.chat|crisp-", RegexOption.IGNORE_CASE))),
        Signature("WhatsApp Business", "Chat Widget", listOf(Regex("wa\\.me|api\\.whatsapp\\.com/send", RegexOption.IGNORE_CASE))),
        Signature("Telegram Widget", "Chat Widget", listOf(Regex("t\\.me|telegram-", RegexOption.IGNORE_CASE))),

        // =============================================
        // COMMENTS & SOCIAL
        // =============================================
        Signature("Disqus", "Comments", listOf(Regex("disqus\\.com|disqus-", RegexOption.IGNORE_CASE))),
        Signature("Facebook Comments", "Comments", listOf(Regex("facebook\\.com/plugins/comments", RegexOption.IGNORE_CASE))),
        Signature("GitHub Gist", "Embedded Content", listOf(Regex("gist\\.github\\.com", RegexOption.IGNORE_CASE))),
        Signature("YouTube Embed", "Embedded Content", listOf(Regex("youtube\\.com/embed|youtube-nocookie\\.com/embed", RegexOption.IGNORE_CASE))),
        Signature("Vimeo Embed", "Embedded Content", listOf(Regex("player\\.vimeo\\.com", RegexOption.IGNORE_CASE))),
        Signature("Twitch Embed", "Embedded Content", listOf(Regex("player\\.twitch\\.tv|clips\\.twitch\\.tv", RegexOption.IGNORE_CASE))),
        Signature("Twitter Embed", "Embedded Content", listOf(Regex("platform\\.twitter\\.com/widgets", RegexOption.IGNORE_CASE))),
        Signature("Instagram Embed", "Embedded Content", listOf(Regex("instagram\\.com/p/|instagr\\.am/p/", RegexOption.IGNORE_CASE))),
        Signature("TikTok Embed", "Embedded Content", listOf(Regex("tiktok\\.com/embed", RegexOption.IGNORE_CASE))),
        Signature("Spotify Embed", "Embedded Content", listOf(Regex("open\\.spotify\\.com/embed", RegexOption.IGNORE_CASE))),
        Signature("SoundCloud Embed", "Embedded Content", listOf(Regex("soundcloud\\.com/player", RegexOption.IGNORE_CASE))),
        Signature("Codepen Embed", "Embedded Content", listOf(Regex("codepen\\.io/embed", RegexOption.IGNORE_CASE))),
        Signature("JSFiddle Embed", "Embedded Content", listOf(Regex("jsfiddle\\.net/embed", RegexOption.IGNORE_CASE))),
        Signature("Google Maps Embed", "Embedded Content", listOf(Regex("google\\.com/maps/embed", RegexOption.IGNORE_CASE))),
        Signature("Google Calendar Embed", "Embedded Content", listOf(Regex("calendar\\.google\\.com/embed", RegexOption.IGNORE_CASE))),
        Signature("Google Drive Embed", "Embedded Content", listOf(Regex("drive\\.google\\.com/file/d/", RegexOption.IGNORE_CASE))),
        Signature("Google Docs Embed", "Embedded Content", listOf(Regex("docs\\.google\\.com/document/d/", RegexOption.IGNORE_CASE))),

        // =============================================
        // SECURITY & COMPLIANCE
        // =============================================
        Signature("reCAPTCHA v2", "Security", listOf(Regex("google\\.com/recaptcha/api\\.js", RegexOption.IGNORE_CASE))),
        Signature("reCAPTCHA v3", "Security", listOf(Regex("google\\.com/recaptcha/api\\.js\\?render", RegexOption.IGNORE_CASE))),
        Signature("hCaptcha", "Security", listOf(Regex("hcaptcha\\.com|hcaptcha-", RegexOption.IGNORE_CASE))),
        Signature("Cloudflare Turnstile", "Security", listOf(Regex("challenges\\.cloudflare\\.com|turnstile", RegexOption.IGNORE_CASE))),
        Signature("Friendly Captcha", "Security", listOf(Regex("friendlycaptcha\\.com|frc-captcha", RegexOption.IGNORE_CASE))),
        Signature("Arkose Labs", "Security", listOf(Regex("arkoselabs\\.com|funcaptcha", RegexOption.IGNORE_CASE))),
        Signature("OneTrust", "Compliance", listOf(Regex("onetrust\\.com|Optanon", RegexOption.IGNORE_CASE))),
        Signature("Cookiebot", "Compliance", listOf(Regex("cookiebot\\.com|cookiebot-", RegexOption.IGNORE_CASE))),
        Signature("CookieYes", "Compliance", listOf(Regex("cookieyes\\.com|cookieyes-", RegexOption.IGNORE_CASE))),
        Signature("Cookie Notice", "Compliance", listOf(Regex("cookie-notice|cookie-notice-", RegexOption.IGNORE_CASE))),
        Signature("Osano", "Compliance", listOf(Regex("osano\\.com|osano-", RegexOption.IGNORE_CASE))),
        Signature("Termly", "Compliance", listOf(Regex("termly\\.io|termly-", RegexOption.IGNORE_CASE))),
        Signature("iubenda", "Compliance", listOf(Regex("iubenda\\.com|iubenda-", RegexOption.IGNORE_CASE))),

        // =============================================
        // FONTS & ASSETS
        // =============================================
        Signature("Google Fonts", "Assets", listOf(Regex("fonts\\.googleapis\\.com|fonts\\.gstatic\\.com", RegexOption.IGNORE_CASE))),
        Signature("Adobe Fonts (Typekit)", "Assets", listOf(Regex("use\\.typekit\\.net|p\\.typekit\\.net", RegexOption.IGNORE_CASE))),
        Signature("Cloudinary", "Image CDN", listOf(Regex("cloudinary\\.com|res\\.cloudinary\\.com", RegexOption.IGNORE_CASE))),
        Signature("Imgix", "Image CDN", listOf(Regex("imgix\\.net|images\\.ctfassets\\.net", RegexOption.IGNORE_CASE))),
        Signature("ImageKit", "Image CDN", listOf(Regex("ik\\.imagekit\\.io|imagekit\\.io", RegexOption.IGNORE_CASE))),
        Signature("Fastly Images", "Image CDN", listOf(Regex("img[0-9]+\\.fastly\\.net", RegexOption.IGNORE_CASE))),
        Signature("Sirv", "Image CDN", listOf(Regex("sirv\\.com|sirv-", RegexOption.IGNORE_CASE))),
        Signature("Uploadcare", "Asset CDN", listOf(Regex("ucarecdn\\.com|uploadcare", RegexOption.IGNORE_CASE))),
        Signature("ImageOptim", "Image CDN", listOf(Regex("imgopt\\.|imageoptim", RegexOption.IGNORE_CASE))),
        Signature("Cloudflare Images", "Image CDN", listOf(Regex("cf-images|cloudflareimages", RegexOption.IGNORE_CASE))),

        // =============================================
        // HEADLESS CMS / API-FIRST
        // =============================================
        Signature("Contentful", "Headless CMS", listOf(Regex("contentful\\.com|ctfassets\\.net", RegexOption.IGNORE_CASE))),
        Signature("Strapi", "Headless CMS", listOf(Regex("strapi|Strapi", RegexOption.IGNORE_CASE))),
        Signature("Sanity", "Headless CMS", listOf(Regex("sanity\\.io|@sanity", RegexOption.IGNORE_CASE))),
        Signature("Prismic", "Headless CMS", listOf(Regex("prismic\\.io|prismic-", RegexOption.IGNORE_CASE))),
        Signature("ButterCMS", "Headless CMS", listOf(Regex("buttercms\\.com|buttercms-", RegexOption.IGNORE_CASE))),
        Signature("Ghost (Headless)", "Headless CMS", listOf(Regex("ghost\\.io|ghost-", RegexOption.IGNORE_CASE))),
        Signature("Directus", "Headless CMS", listOf(Regex("directus\\.io|directus-", RegexOption.IGNORE_CASE))),
        Signature("Payload CMS", "Headless CMS", listOf(Regex("payloadcms|Payload CMS", RegexOption.IGNORE_CASE))),
        Signature("WordPress (REST API)", "Headless CMS", listOf(Regex("wp-json/wp/v2", RegexOption.IGNORE_CASE))),

        // =============================================
        // ANALYTICS (ADDITIONAL)
        // =============================================
        Signature("Fathom Analytics", "Analytics", listOf(Regex("fathom\\.com|fathom-", RegexOption.IGNORE_CASE))),
        Signature("Plausible Analytics", "Analytics", listOf(Regex("plausible\\.io|plausible-", RegexOption.IGNORE_CASE))),
        Signature("Umami", "Analytics", listOf(Regex("umami\\.is|umami-", RegexOption.IGNORE_CASE))),
        Signature("Simple Analytics", "Analytics", listOf(Regex("simpleanalytics\\.com|simpleanalytics-", RegexOption.IGNORE_CASE))),
        Signature("Countly", "Analytics", listOf(Regex("countly\\.com|countly-", RegexOption.IGNORE_CASE))),
        Signature("PostHog", "Analytics", listOf(Regex("posthog\\.com|posthog-", RegexOption.IGNORE_CASE))),
        Signature("RudderStack", "Analytics", listOf(Regex("rudderstack\\.com|rudder-", RegexOption.IGNORE_CASE))),

        // =============================================
        // A/B TESTING & PERSONALIZATION
        // =============================================
        Signature("Google Optimize", "Optimization", listOf(Regex("optimize\\.google\\.com|googleoptimize", RegexOption.IGNORE_CASE))),
        Signature("Optimizely", "A/B Testing", listOf(Regex("optimizely\\.com|optimizely-", RegexOption.IGNORE_CASE))),
        Signature("VWO (Visual Website Optimizer)", "A/B Testing", listOf(Regex("vwo\\.com|vwo-", RegexOption.IGNORE_CASE))),
        Signature("Hotjar (Surveys)", "A/B Testing", listOf(Regex("hotjar\\.com/survey", RegexOption.IGNORE_CASE))),
        Signature("AB Tasty", "A/B Testing", listOf(Regex("abtasty\\.com|abtasty-", RegexOption.IGNORE_CASE))),
        Signature("Kameleoon", "A/B Testing", listOf(Regex("kameleoon\\.com|kameleoon-", RegexOption.IGNORE_CASE))),

        // =============================================
        // CUSTOMER FEEDBACK & SURVEYS
        // =============================================
        Signature("Typeform", "Form / Survey", listOf(Regex("typeform\\.com|typeform-", RegexOption.IGNORE_CASE))),
        Signature("Google Forms", "Form / Survey", listOf(Regex("docs\\.google\\.com/forms", RegexOption.IGNORE_CASE))),
        Signature("SurveyMonkey", "Form / Survey", listOf(Regex("surveymonkey\\.com|sm-", RegexOption.IGNORE_CASE))),
        Signature("Qualtrics", "Form / Survey", listOf(Regex("qualtrics\\.com|qualtrics-", RegexOption.IGNORE_CASE))),
        Signature("JotForm", "Form / Survey", listOf(Regex("jotform\\.com|jotform-", RegexOption.IGNORE_CASE))),
        Signature("Cognito Forms", "Form / Survey", listOf(Regex("cognitoforms\\.com|cognito-", RegexOption.IGNORE_CASE))),
        Signature("Tally", "Form / Survey", listOf(Regex("tally\\.so|tally-", RegexOption.IGNORE_CASE))),
        Signature("Paperform", "Form / Survey", listOf(Regex("paperform\\.co|paperform-", RegexOption.IGNORE_CASE))),

        // =============================================
        // HOSTING & PLATFORM
        // =============================================
        Signature("GitHub Pages", "Hosting", listOf(Regex("github\\.io", RegexOption.IGNORE_CASE))),
        Signature("GitLab Pages", "Hosting", listOf(Regex("gitlab\\.io", RegexOption.IGNORE_CASE))),
        Signature("Bitbucket Pages", "Hosting", listOf(Regex("bitbucket\\.io", RegexOption.IGNORE_CASE))),
        Signature("Heroku", "PaaS", listOf(Regex("herokuapp\\.com|heroku", RegexOption.IGNORE_CASE))),
        Signature("Railway", "PaaS", listOf(Regex("railway\\.app|railway-", RegexOption.IGNORE_CASE))),
        Signature("Render", "PaaS", listOf(Regex("render\\.com|onrender\\.com", RegexOption.IGNORE_CASE))),
        Signature("Platform.sh", "PaaS", listOf(Regex("platform\\.sh|platformsh", RegexOption.IGNORE_CASE))),
        Signature("Fly.io", "PaaS", listOf(Regex("fly\\.io|fly-", RegexOption.IGNORE_CASE))),
        Signature("Koyeb", "PaaS", listOf(Regex("koyeb\\.app|koyeb", RegexOption.IGNORE_CASE))),
        Signature("Deno Deploy", "PaaS", listOf(Regex("deno\\.dev|deno-", RegexOption.IGNORE_CASE))),
        Signature("AWS (S3 Static)", "Cloud", listOf(Regex("s3\\.amazonaws\\.com|s3-website", RegexOption.IGNORE_CASE))),
        Signature("AWS (Amplify)", "Cloud", listOf(Regex("amplifyapp\\.com|aws-amplify", RegexOption.IGNORE_CASE))),
        Signature("Azure (Static Web Apps)", "Cloud", listOf(Regex("azurestaticapps\\.net|azurewebsites\\.net", RegexOption.IGNORE_CASE))),
        Signature("GCP (App Engine)", "Cloud", listOf(Regex("appspot\\.com|googleapis\\.com/gae", RegexOption.IGNORE_CASE))),
        Signature("Firebase Hosting", "Cloud", listOf(Regex("firebaseapp\\.com|web\\.app", RegexOption.IGNORE_CASE))),
        Signature("Cloudflare Pages", "Cloud", listOf(Regex("pages\\.dev|cfpages", RegexOption.IGNORE_CASE))),

        // =============================================
        // SSL / TLS / SECURITY HEADERS
        // =============================================
        Signature("HSTS Preload", "Security", listOf(Regex("Strict-Transport-Security|max-age=31536000", RegexOption.IGNORE_CASE))),
        Signature("Content Security Policy", "Security", listOf(Regex("Content-Security-Policy", RegexOption.IGNORE_CASE))),
        Signature("HTTP Strict Transport Security", "Security", listOf(Regex("Strict-Transport-Security", RegexOption.IGNORE_CASE))),
        Signature("X-Frame-Options", "Security", listOf(Regex("X-Frame-Options", RegexOption.IGNORE_CASE))),
        Signature("X-Content-Type-Options", "Security", listOf(Regex("X-Content-Type-Options", RegexOption.IGNORE_CASE))),

        // =============================================
        // BUILD TOOLS & CI/CD
        // =============================================
        Signature("Webpack", "Build Tool", listOf(Regex("webpack|__webpack_", RegexOption.IGNORE_CASE))),
        Signature("Vite", "Build Tool", listOf(Regex("vite|@vite", RegexOption.IGNORE_CASE))),
        Signature("Parcel", "Build Tool", listOf(Regex("parcel|Parcel", RegexOption.IGNORE_CASE))),
        Signature("Rollup", "Build Tool", listOf(Regex("rollup\\.js|rollup-", RegexOption.IGNORE_CASE))),
        Signature("Esbuild", "Build Tool", listOf(Regex("esbuild|esbuild\\.", RegexOption.IGNORE_CASE))),
        Signature("Turbo", "Build Tool", listOf(Regex("turbopack|turbo-", RegexOption.IGNORE_CASE))),
        Signature("Gulp", "Build Tool", listOf(Regex("gulp|gulp\\.", RegexOption.IGNORE_CASE))),
        Signature("Grunt", "Build Tool", listOf(Regex("grunt|grunt-", RegexOption.IGNORE_CASE))),
        Signature("Babel", "Build Tool", listOf(Regex("babel-standalone|@babel", RegexOption.IGNORE_CASE))),
        Signature("SWC", "Build Tool", listOf(Regex("swc|@swc", RegexOption.IGNORE_CASE))),
        Signature("Jenkins", "CI/CD", listOf(Regex("jenkins|Jenkins", RegexOption.IGNORE_CASE))),
        Signature("GitHub Actions", "CI/CD", listOf(Regex("github\\.com/.*/actions|runs-on", RegexOption.IGNORE_CASE))),
        Signature("GitLab CI", "CI/CD", listOf(Regex("gitlab-ci\\.gitlab-ci", RegexOption.IGNORE_CASE))),
        Signature("CircleCI", "CI/CD", listOf(Regex("circleci|CircleCI", RegexOption.IGNORE_CASE))),

        // =============================================
        // DATABASE & STORAGE (EXTRA)
        // =============================================
        Signature("CouchDB", "Database", listOf(Regex("couchdb|CouchDB", RegexOption.IGNORE_CASE))),
        Signature("Neo4j", "Graph Database", listOf(Regex("neo4j|Neo4j", RegexOption.IGNORE_CASE))),
        Signature("Cassandra", "Database", listOf(Regex("cassandra|Cassandra", RegexOption.IGNORE_CASE))),
        Signature("DynamoDB", "Database", listOf(Regex("dynamodb|DynamoDB", RegexOption.IGNORE_CASE))),
        Signature("Firestore", "Database", listOf(Regex("firestore|Firestore", RegexOption.IGNORE_CASE))),
        Signature("Supabase Storage", "Storage", listOf(Regex("supabase\\.co/storage", RegexOption.IGNORE_CASE))),
        Signature("AWS S3", "Storage", listOf(Regex("s3\\.amazonaws|amazonaws\\.com/s3", RegexOption.IGNORE_CASE))),
        Signature("Google Cloud Storage", "Storage", listOf(Regex("storage\\.googleapis\\.com", RegexOption.IGNORE_CASE))),
        Signature("Azure Blob Storage", "Storage", listOf(Regex("blob\\.core\\.windows\\.net", RegexOption.IGNORE_CASE))),
        Signature("DigitalOcean Spaces", "Storage", listOf(Regex("digitaloceanspaces\\.com", RegexOption.IGNORE_CASE))),
        Signature("Backblaze B2", "Storage", listOf(Regex("backblazeb2\\.com|b2-", RegexOption.IGNORE_CASE))),

        // =============================================
        // MONITORING & OBSERVABILITY
        // =============================================
        Signature("New Relic", "Monitoring", listOf(Regex("newrelic\\.com|nrjs|NRJS", RegexOption.IGNORE_CASE))),
        Signature("Datadog", "Monitoring", listOf(Regex("datadog|DD_RUM", RegexOption.IGNORE_CASE))),
        Signature("Sentry", "Error Tracking", listOf(Regex("sentry\\.io|sentry-|Sentry\\.init", RegexOption.IGNORE_CASE))),
        Signature("Rollbar", "Error Tracking", listOf(Regex("rollbar\\.com|rollbar-", RegexOption.IGNORE_CASE))),
        Signature("LogRocket", "Monitoring", listOf(Regex("logrocket\\.com|logrocket-", RegexOption.IGNORE_CASE))),
        Signature("TrackJS", "Error Tracking", listOf(Regex("trackjs\\.com|trackjs-", RegexOption.IGNORE_CASE))),
        Signature("Bugsnag", "Error Tracking", listOf(Regex("bugsnag\\.com|bugsnag-", RegexOption.IGNORE_CASE))),
        Signature("AppSignal", "Monitoring", listOf(Regex("appsignal\\.com|appsignal-", RegexOption.IGNORE_CASE))),
        Signature("Pingdom", "Monitoring", listOf(Regex("pingdom\\.com|pingdom-", RegexOption.IGNORE_CASE))),
        Signature("Statuspage", "Monitoring", listOf(Regex("statuspage\\.io|atlassian-statuspage", RegexOption.IGNORE_CASE))),

        // =============================================
        // VULNERABILITY & SECURITY (PENTEST-FOCUSED)
        // =============================================
        Signature("PHPInfo", "Security Leak", listOf(Regex("phpinfo\\(\\)|phpinfo\\.php", RegexOption.IGNORE_CASE)), RiskLevel.DANGEROUS, null, "Exposed PHP info page leaks system configuration."),
        Signature("Debug Mode", "Security Leak", listOf(Regex("debug=1|app_debug|debug_mode", RegexOption.IGNORE_CASE)), RiskLevel.DANGEROUS, null, "Debug mode enabled in production."),
        Signature("Directory Listing", "Security Leak", listOf(Regex("Index of /|Parent Directory|Directory Listing", RegexOption.IGNORE_CASE)), RiskLevel.CAUTION, null, "Directory listing may be enabled."),
        Signature("Default Credential Page", "Security Leak", listOf(Regex("admin|dashboard|wp-admin|login", RegexOption.IGNORE_CASE)), RiskLevel.CAUTION, null, "Common admin/login page detected."),
        Signature("Web Shell", "Security Leak", listOf(Regex("shell\\.php|cmd\\.php|c99|r57", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "Potential web shell detected."),
        Signature("phpMyAdmin", "Admin Tool", listOf(Regex("phpmyadmin|pma_", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, "Various CVEs", "phpMyAdmin exposed - common attack vector."),
        Signature("Jenkins (Exposed)", "CI/CD", listOf(Regex("jenkins/login|jenkins/script", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, "CVE-2024-23897", "Exposed Jenkins instance."),
        Signature("Swagger / OpenAPI UI", "API Docs", listOf(Regex("swagger-ui|swaggerui|openapi", RegexOption.IGNORE_CASE)), RiskLevel.CAUTION, null, "API documentation may leak endpoints."),
        Signature("GraphiQL / GraphQL Explorer", "API Explorer", listOf(Regex("graphiql|graphql-playground", RegexOption.IGNORE_CASE)), RiskLevel.CAUTION, null, "GraphQL introspection maybe enabled."),
        Signature("Exposed .env File", "Security Leak", listOf(Regex("\\.env|APP_KEY|DB_PASSWORD", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "Potential environment file exposure."),
        Signature("Exposed .git Folder", "Security Leak", listOf(Regex("\\.git/config|\\.git/HEAD", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "Git repository exposed - full source code leak."),
        Signature("Exposed .svn Folder", "Security Leak", listOf(Regex("\\.svn/entries", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "SVN metadata exposed."),
        Signature("Exposed Backup Files", "Security Leak", listOf(Regex("\\.bak|\\.old|\\.backup|\\.sql\\.zip|\\.tar\\.gz", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "Backup or database dump file exposed."),
        Signature("Test / Staging Environment", "Security Leak", listOf(Regex("test|staging|dev\\.|qa\\.", RegexOption.IGNORE_CASE)), RiskLevel.CAUTION, null, "Possible test/staging environment detected."),
        Signature("XSS Probe", "Security", listOf(Regex("<script>alert|<img src=x onerror=", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "Reflected XSS probe response detected."),
        Signature("SQL Error", "Security Leak", listOf(Regex("SQL syntax|You have an error in your SQL|mysql_fetch|ORA-", RegexOption.IGNORE_CASE)), RiskLevel.CRITICAL, null, "SQL error message leaked - potential SQL injection."),
        Signature("Stack Trace", "Security Leak", listOf(Regex("Stack trace:|at \\S+\\.\\S+\\(", RegexOption.IGNORE_CASE)), RiskLevel.DANGEROUS, null, "Stack trace exposed - information disclosure."),

        // =============================================
        // API & INTEGRATION
        // =============================================
        Signature("Auth0", "Authentication", listOf(Regex("auth0\\.com|auth0-", RegexOption.IGNORE_CASE))),
        Signature("Okta", "Authentication", listOf(Regex("okta\\.com|okta-", RegexOption.IGNORE_CASE))),
        Signature("Clerk", "Authentication", listOf(Regex("clerk\\.com|@clerk", RegexOption.IGNORE_CASE))),
        Signature("NextAuth.js", "Authentication", listOf(Regex("next-auth|nextauth", RegexOption.IGNORE_CASE))),
        Signature("Auth.js", "Authentication", listOf(Regex("authjs|AuthJS", RegexOption.IGNORE_CASE))),
        Signature("Passport.js", "Authentication", listOf(Regex("passport\\.js|passport-", RegexOption.IGNORE_CASE))),
        Signature("Firebase Auth", "Authentication", listOf(Regex("firebase-auth|firebase\\.auth", RegexOption.IGNORE_CASE))),
        Signature("Supabase Auth", "Authentication", listOf(Regex("supabase\\.co/auth|supabase-js-auth", RegexOption.IGNORE_CASE))),
        Signature("Amazon Cognito", "Authentication", listOf(Regex("cognito|amazoncognito", RegexOption.IGNORE_CASE))),
        Signature("Azure AD / B2C", "Authentication", listOf(Regex("login\\.microsoftonline\\.com|b2clogin", RegexOption.IGNORE_CASE))),
        Signature("Google Sign-In", "Authentication", listOf(Regex("accounts\\.google\\.com/gsi|google-signin", RegexOption.IGNORE_CASE))),
        Signature("Sign in with Apple", "Authentication", listOf(Regex("appleid\\.apple\\.com|apple-auth", RegexOption.IGNORE_CASE))),
        Signature("GitHub OAuth", "Authentication", listOf(Regex("github\\.com/login/oauth", RegexOption.IGNORE_CASE))),
        Signature("Slack OAuth", "Authentication", listOf(Regex("slack\\.com/oauth", RegexOption.IGNORE_CASE))),
        Signature("Discord OAuth", "Authentication", listOf(Regex("discord\\.com/api/oauth", RegexOption.IGNORE_CASE))),

        // =============================================
        // WEB3 / BLOCKCHAIN
        // =============================================
        Signature("MetaMask", "Web3", listOf(Regex("metamask|ethereum\\.enable", RegexOption.IGNORE_CASE))),
        Signature("WalletConnect", "Web3", listOf(Regex("walletconnect|wallet-connect", RegexOption.IGNORE_CASE))),
        Signature("Web3.js", "Web3", listOf(Regex("web3\\.min\\.js|web3\\.js", RegexOption.IGNORE_CASE))),
        Signature("Ethers.js", "Web3", listOf(Regex("ethers\\.js|ethers-", RegexOption.IGNORE_CASE))),
        Signature("ThirdWeb", "Web3", listOf(Regex("thirdweb|thirdweb-", RegexOption.IGNORE_CASE))),
        Signature("RainbowKit", "Web3", listOf(Regex("rainbowkit|@rainbow-me", RegexOption.IGNORE_CASE))),

        // =============================================
        // MAPS & GEOLOCATION
        // =============================================
        Signature("Google Maps", "Maps", listOf(Regex("maps\\.googleapis\\.com|maps\\.gstatic\\.com", RegexOption.IGNORE_CASE))),
        Signature("Mapbox", "Maps", listOf(Regex("api\\.mapbox\\.com|mapbox-", RegexOption.IGNORE_CASE))),
        Signature("Leaflet", "Maps", listOf(Regex("leaflet\\.js|leaflet\\.css", RegexOption.IGNORE_CASE))),
        Signature("OpenStreetMap", "Maps", listOf(Regex("openstreetmap\\.org|tile\\.openstreetmap", RegexOption.IGNORE_CASE))),
        Signature("MapQuest", "Maps", listOf(Regex("mapquest\\.com|mapquestapi", RegexOption.IGNORE_CASE))),
        Signature("Here Maps", "Maps", listOf(Regex("hereapi\\.com|here\\.com/maps", RegexOption.IGNORE_CASE))),
        Signature("Bing Maps", "Maps", listOf(Regex("bing\\.com/maps|dev\\.virtualearth", RegexOption.IGNORE_CASE)))
    )

    fun analyze(html: String): List<Technology> {
        val detected = mutableListOf<Technology>()
        signatures.forEach { sig ->
            if (sig.patterns.any { it.containsMatchIn(html) }) {
                detected.add(Technology(
                    name = sig.name,
                    category = sig.category,
                    riskLevel = sig.riskLevel,
                    cveId = sig.cve,
                    description = sig.description
                ))
            }
        }
        return detected.distinctBy { it.name }
    }
}