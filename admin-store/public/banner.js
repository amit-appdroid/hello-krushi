
function clickUploadImage(inputField, imgPreview) {
    console.log(inputField, imgPreview)
    if (inputField === 'uploadBannerAdd') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById(inputField);
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(imgPreview).src = 'https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`HKSBanners/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(imgPreview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(imgPreview).src = 'https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif';
            swal("Please upload a file");
        }
    } else if (inputField === 'uploadBannerUpdate') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById(inputField);
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(imgPreview).src = 'https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`HKSBanners/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(imgPreview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(imgPreview).src = 'https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif';
            swal("Please upload a file");
        }
    }
}


function clickToCreateBanner(id) {

    var uploadedBannerAddPreview = document.getElementById('uploadedBannerAddPreview');
    var viewBanner = document.getElementById('viewBanner');
    if (
        uploadedBannerAddPreview.src !== ('' || 'https://cdn-icons-png.freepik.com/512/68/68857.png')
    ) {
        document.getElementById(id).innerHTML = `<img src='https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif' style="width: 25px; height: 25px;" alt="loading.." />`;

        firebase.firestore().collection('HKSBanners').add({
            bannerImg: uploadedBannerAddPreview.src,
            view: viewBanner.value,
            date: firebase.firestore.Timestamp.fromDate(new Date())
        }).then(() => {
            $("#add-Banner").modal('hide');
            swal("Successfully", "Banner created successfully..", 'success').then(() => {
                document.getElementById('uploadedBannerAddPreview').src = 'https://cdn-icons-png.freepik.com/512/68/68857.png';
                rendercardata();
                document.getElementById(id).innerHTML = 'Create Banner';
            })
        })
    } else {
        document.getElementById(id).innerHTML = 'Create Banner';
        if (uploadedBannerAddPreview.src === ('' || 'https://cdn-icons-png.freepik.com/512/68/68857.png')) {
            swal("Please fill upload image")
        }
    }


}


document.getElementById('loadingProgress').classList.remove('d-none');
document.getElementById('renderCardBody').classList.add('d-none');
var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var tempcollection = [];
var serNo = 0;
var lastvisible;
var query = firebase.firestore().collection('HKSBanners').orderBy('date', 'desc');
var LoadMore = document.getElementById('LoadMore');

function rendercardata() {
    originalcollection = [];
    tempcollection = [];
    serNo = 0;
    lastvisible;
    $("#renderBannersInfo").html('');
    query.limit(10).get().then((querySnapshot) => {
        lastvisible = querySnapshot.docs[querySnapshot.size - 1];

        querySnapshot.forEach((doc) => {
            tempcollection.push({
                serNo: ++serNo,
                docid: doc.id,
                ...doc.data()
            });
        })
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;
        console.log(tempcollection)
        if (tempcollection.length <= 0) {
            document.getElementById('loadingProgress').classList.remove('d-none');
            document.getElementById('renderCardBody').classList.add('d-none');
            LoadMore.classList.add('d-none');
            $("#renderBannersInfo").append(`
                <div class="text-center m-auto">
                    <lottie-player src="https://assets4.lottiefiles.com/packages/lf20_TenFHC0Jlx.json" background="transparent" speed="1" style="margin: auto; width: 300px; height: 300px;" loop autoplay></lottie-player>
                </div>
            `);
        } else {
            document.getElementById('loadingProgress').classList.add('d-none');
            document.getElementById('renderCardBody').classList.remove('d-none');
            LoadMore.classList.remove('d-none');
            renderCards(originalcollection, pagestatus);
        }
    }).then(() => {
    })
}
rendercardata();



function renderCards(data, status) {

    const collectionData = data[status];

    collectionData.forEach((item) => {

        $("#renderBannersInfo").append(`
            <div class="col-6 col-sm-6 col-md-6 col-xl-4 col-lg-4" id="${item.docid}-banner-remove" >
                <div class="card border-1 shadow-none rounded-0">
                <img id="bannerpreview-${item.docid}" src="${item.bannerImg}" style="width: 100%; height: 250px; object-fit: cover;" alt="${item.serNo} banner" />
                    <div class="card-footer border-0 shadow-none rounded-0 bg-transparent text-center">
                        <button class="btn btn-info btn-sm border-0 shadow-sm" type="button" id="${item.docid}" onclick="editProduct('${item.docid}')" data-bs-toggle='modal' data-bs-target='#update-Banner'>
                            <i class="fa-solid fa-pencil-alt"></i>
                        </button>
                        <button class="btn btn-danger border-0 shadow-sm btn-sm" type="button" id="${item.docid}" onclick="deleteProduct('${item.docid}')">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </div> 
            </div> 
        `);
    });
}


async function LoadMoreBanners() {

    tempcollection = [];

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        const querySnapshot = await query.startAfter(lastvisible).limit(10).get();
        if (querySnapshot.size === 0) {
            LoadMore.disabled = true;
            swal("There is no data available");
        } else {

            lastvisible = querySnapshot.docs[querySnapshot.size - 1];

            querySnapshot.forEach((doc) => {
                tempcollection.push({
                    serNo: ++serNo,
                    docid: doc.id,
                    ...doc.data()
                });
            })

            originalcollection[pagestatus] = tempcollection;
            renderCards(originalcollection, pagestatus);
        }

    }

}

function deleteProduct(id) {
    console.log(id);

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Banner",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("HKSBanners").doc(id).delete()
            .then(function () {
                document.getElementById(`${id}-banner-remove`).remove();
                swal("Successfull", "Banner Deleted ", "success")
                rendercardata();
            })

    })
}
var BannerDocID = '';


function editProduct(id) {
    console.log(id);
    BannerDocID = id;
    var uploadedBannerUpdatePreview = document.getElementById('uploadedBannerUpdatePreview');
    var viewBanner = document.getElementById('viewBannerUpdate');
    firebase.firestore().collection('HKSBanners').doc(id).get().then((doc) => {
        uploadedBannerUpdatePreview.src = doc.data().bannerImg;
        viewBanner.value = doc.data().view;
    })

}


function clickToUpdateBanner(id) {

    var uploadedBannerUpdatePreview = document.getElementById('uploadedBannerUpdatePreview');
    var viewBanner = document.getElementById('viewBannerUpdate');

    if (
        uploadedBannerUpdatePreview.src !== ('' || 'https://cdn-icons-png.freepik.com/512/68/68857.png')
    ) {
        document.getElementById(id).innerHTML = `<img src='https://global.discourse-cdn.com/sitepoint/original/3X/e/3/e352b26bbfa8b233050087d6cb32667da3ff809c.gif' style="width: 25px; height: 25px;" alt="loading.." />`;

        firebase.firestore().collection('HKSBanners').doc(BannerDocID).update({
            bannerImg: uploadedBannerUpdatePreview.src,
            view: viewBanner.value,
        }).then(() => {

            document.getElementById(`bannerpreview-${BannerDocID}`).src = uploadedBannerUpdatePreview.src;
            swal("Successfully", "Banner Updated successfully..", 'success').then(() => {
                $("#update-Banner").modal('hide');
                document.getElementById(id).innerHTML = 'Update Banner';
            });
        })
    } else {
        document.getElementById(id).innerHTML = 'Update Banner';
        if (uploadedBannerUpdatePreview.src === ('' || 'https://cdn-icons-png.freepik.com/512/68/68857.png')) {
            swal("Please fill upload image")
        }
    }


}
